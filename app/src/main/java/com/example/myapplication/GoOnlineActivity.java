package com.example.myapplication;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import android.widget.Toast;
import android.widget.EditText;
// ייבואים עבור תפריט הניווט הצידי
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import android.view.Gravity;
import android.widget.ImageButton;
import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;
// ייבואים עבור מסך הצ'אט
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.auth.FirebaseUser;
import android.util.Log;

public class GoOnlineActivity extends AppCompatActivity {
    // משתנים עבור הצ'אט
    private RecyclerView recyclerViewChat;
    private ChatAdapter chatAdapter;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private String currentUserName;
    /**
     * Initializes the Activity, sets up the toolbar, connects Firebase Auth/Firestore, 
     * sets up the Navigation Drawer, binds the RecyclerView chat interface and message sending button,
     * and performs the admin authorization status check.
     * @param savedInstanceState A Bundle containing the activity's previously frozen state, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_go_online);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());
        
        // Initialize Firebase instances
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        
        if (user != null) {
            currentUserId = user.getUid();
            String email = user.getEmail();
            currentUserName = (email != null && email.contains("@")) ? email.split("@")[0] : "אנונימי";
        } else {
            startActivity(new Intent(this, OpeningScreen.class));
            finish();
            return;
        }

        // Sets up the RecyclerView which is the scrolling list that holds all chat messages.
        //LinearLayoutManager to arrange items vertically.
        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        // Stack from bottom so newest messages appear at the bottom of the screen!
        layoutManager.setStackFromEnd(true);
        recyclerViewChat.setLayoutManager(layoutManager);

        // Creates the ChatAdapter which is responsible for taking our ChatMessage data
        // and putting it into the item_chat_message.xml layout for each row.
        chatAdapter = new ChatAdapter(currentUserId, new ChatAdapter.OnMessageInteractionListener() {
            @Override
            public void onLikeClicked(ChatMessage message) {
                // When the like button is clicked, we call our toggle method
                toggleLikeDislike(message, true);
            }

            @Override
            public void onDislikeClicked(ChatMessage message) {
                // When the dislike button is clicked, we call our toggle method
                toggleLikeDislike(message, false);
            }

            @Override
            public void onDeleteClicked(ChatMessage message) {
                // When the delete button is clicked by an admin, we call our delete method
                deleteMessage(message);
            }
        });
        recyclerViewChat.setAdapter(chatAdapter);

        // Check if the current user has administrative permissions in the database
        checkAdminStatus();

        // Calls the method to start listening for new messages from the database
        loadMessages();
        
        // Finds the message input box and the send button
        EditText edtMessage = findViewById(R.id.edtMessage);
        findViewById(R.id.btnSend).setOnClickListener(v -> {
            // Gets the text the user typed
            String text = edtMessage.getText().toString().trim();
            if (text.isEmpty()) {
                // If it's empty, show an error message
                Toast.makeText(this, "ההודעה ריקה", Toast.LENGTH_SHORT).show();
            } else {
                // If it's not empty, send it to Firestore and clear the input box
                sendMessage(text);
                edtMessage.setText("");
            }
        });

        // Drawer setup
        DrawerLayout drawerLayout = findViewById(R.id.drawer_layout);
        ImageButton btnMenuToggle = findViewById(R.id.btnMenuToggle);
        btnMenuToggle.setOnClickListener(v -> drawerLayout.openDrawer(Gravity.LEFT));

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_movies) {
                startActivity(new Intent(GoOnlineActivity.this, MainActivity.class));
                finish(); // Close this activity to return to main
            } else if (id == R.id.nav_notes) {
                startActivity(new Intent(GoOnlineActivity.this, NotesActivity.class));
                finish();
            } else if (id == R.id.nav_online) {
                // Already here
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(GoOnlineActivity.this, OpeningScreen.class));
                finish();
            }
            drawerLayout.closeDrawer(Gravity.LEFT);
            return true;
        });
    }

    /**
     * Queries the Firestore "users" database collection for the current user's profile
     * to check if "isAdmin" is set to true. Fails over to an email check (checking if 
     * email contains "admin") in case the document is missing or an error occurs.
     */
    private void checkAdminStatus() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String email = user.getEmail();
        db.collection("users").document(currentUserId).get()
            .addOnSuccessListener(documentSnapshot -> {
                boolean isAdmin = false;
                if (documentSnapshot.exists() && documentSnapshot.contains("isAdmin")) {
                    Boolean adminVal = documentSnapshot.getBoolean("isAdmin");
                    isAdmin = (adminVal != null && adminVal);
                } else {
                    // Fallback to checking the email address
                    isAdmin = (email != null && email.toLowerCase().contains("admin"));
                }
                chatAdapter.setAdmin(isAdmin);
            })
            .addOnFailureListener(e -> {
                // Robust fallback if offline or Firestore query fails
                boolean isAdmin = (email != null && email.toLowerCase().contains("admin"));
                chatAdapter.setAdmin(isAdmin);
            });
    }

    /**
     * Establishes a real-time listener on the "chat_messages" collection in Firestore.
     * Orders the message history chronologically (ascending) and triggers visual updates
     * to the list via the ChatAdapter whenever messages are added, modified, or deleted.
     */
    private void loadMessages() {
        db.collection("chat_messages")
            .orderBy("timestamp", Query.Direction.ASCENDING) // Sorts by time so oldest is top, newest is bottom
            .addSnapshotListener((value, error) -> {
                // If there's an error (like Security Rules blocking access), we log it
                if (error != null) {
                    Log.w("GoOnlineActivity", "Listen failed.", error);
                    Toast.makeText(this, "שגיאת התחברות: ייתכן וחסרות הרשאות במסד הנתונים", Toast.LENGTH_LONG).show();
                    return;
                }

                // Create a fresh list to hold the downloaded messages
                List<ChatMessage> messages = new ArrayList<>();
                // Loop through every message document we got from Firestore
                for (QueryDocumentSnapshot doc : value) {
                    // Convert the raw database document into our ChatMessage object
                    ChatMessage msg = doc.toObject(ChatMessage.class);
                    msg.setId(doc.getId()); // Save the unique database ID to the object
                    messages.add(msg); // Add it to our list
                }
                
                // Give the fresh list of messages to the adapter to show on the screen
                chatAdapter.setMessages(messages);
                
                // If there are messages, automatically scroll to the very bottom so we see the newest one
                if (messages.size() > 0) {
                    recyclerViewChat.scrollToPosition(messages.size() - 1);
                }
            });
    }

    /**
     * Uploads a new ChatMessage to the "chat_messages" collection on Firebase Firestore.
     * @param text The actual message string typed by the user to be sent.
     */
    private void sendMessage(String text) {
        // Create the message object with the sender's name, the text, and the current time
        ChatMessage message = new ChatMessage(currentUserName, text, System.currentTimeMillis());
        
        // Add it to the "chat_messages" collection in Firestore
        db.collection("chat_messages").add(message)
            .addOnFailureListener(e -> Toast.makeText(this, "שגיאה בשליחת ההודעה", Toast.LENGTH_SHORT).show());
    }

    /**
     * Toggles a user's recommendation (Like or Dislike) on a specific chat message.
     * Updates arrays in the Firestore document containing user IDs to ensure single-vote restrictions.
     * @param message The chat message entity to apply the interaction toggle onto.
     * @param isLike True if toggling a Like; false if toggling a Dislike.
     */
    private void toggleLikeDislike(ChatMessage message, boolean isLike) {
        List<String> likedBy = message.getLikedBy() != null ? message.getLikedBy() : new ArrayList<>();
        List<String> dislikedBy = message.getDislikedBy() != null ? message.getDislikedBy() : new ArrayList<>();

        if (isLike) {
            if (likedBy.contains(currentUserId)) {
                likedBy.remove(currentUserId);
            } else {
                likedBy.add(currentUserId);
                dislikedBy.remove(currentUserId); // Remove dislike if changing to like
            }
        } else {
            if (dislikedBy.contains(currentUserId)) {
                dislikedBy.remove(currentUserId);
            } else {
                dislikedBy.add(currentUserId);
                likedBy.remove(currentUserId); // Remove like if changing to dislike
            }
        }

        db.collection("chat_messages").document(message.getId())
            .update("likedBy", likedBy, "dislikedBy", dislikedBy)
            .addOnFailureListener(e -> Toast.makeText(this, "שגיאה בעדכון", Toast.LENGTH_SHORT).show());
    }

    /**
     * Deletes a specific message document from the "chat_messages" collection in Firestore.
     * This operation is only accessible to users with verified administrative privileges.
     * @param message The chat message entity selected to be deleted.
     */
    private void deleteMessage(ChatMessage message) {
        if (message.getId() == null) return;
        
        db.collection("chat_messages").document(message.getId())
            .delete()
            .addOnSuccessListener(aVoid -> Toast.makeText(this, "ההודעה נמחקה בהצלחה", Toast.LENGTH_SHORT).show())
            .addOnFailureListener(e -> Toast.makeText(this, "שגיאה במחיקת ההודעה: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
