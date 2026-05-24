package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class NotesActivity extends AppCompatActivity {
    private RecyclerView recyclerViewNotes;
    private NoteAdapter noteAdapter;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userId;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            userId = currentUser.getUid();
        } else {
            // Not logged in, redirect to login
            startActivity(new Intent(this, OpeningScreen.class));
            finish();
            return;
        }

        // Toolbar setup
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // RecyclerView setup
        recyclerViewNotes = findViewById(R.id.recyclerViewNotes);
        recyclerViewNotes.setLayoutManager(new LinearLayoutManager(this));

        // NoteAdapter setup
        noteAdapter = new NoteAdapter(new NoteAdapter.OnNoteInteractionListener() {
            @Override
            public void onDeleteClicked(Note note) {
                deleteNoteFromFirestore(note);
            }

            @Override
            public void onNoteClicked(Note note) {
                // טיפול בלחיצה על פתק לצורך עריכתו
                showEditNoteDialog(note);
            }
        });
        recyclerViewNotes.setAdapter(noteAdapter);

        // Load existing notes in real-time
        loadUserNotes();

        // FAB setup for adding a new note
        FloatingActionButton fabAddNote = findViewById(R.id.fabAddNote);
        fabAddNote.setOnClickListener(v -> showAddNoteDialog());

        // Drawer setup
        drawerLayout = findViewById(R.id.drawer_layout);
        ImageButton btnMenuToggle = findViewById(R.id.btnMenuToggle);
        btnMenuToggle.setOnClickListener(v -> drawerLayout.openDrawer(Gravity.LEFT));

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_movies) {
                startActivity(new Intent(NotesActivity.this, MainActivity.class));
                finish();
            } else if (id == R.id.nav_notes) {
                // Already here
            } else if (id == R.id.nav_online) {
                startActivity(new Intent(NotesActivity.this, GoOnlineActivity.class));
                finish();
            } else if (id == R.id.nav_logout) {
                mAuth.signOut();
                startActivity(new Intent(NotesActivity.this, OpeningScreen.class));
                finish();
            }
            drawerLayout.closeDrawer(Gravity.LEFT);
            return true;
        });
    }

    private void loadUserNotes() {
        if (userId == null) return;

        db.collection("users").document(userId).collection("notes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.w("NotesActivity", "Listen failed.", error);
                        Toast.makeText(this, "שגיאה בטעינת הפתקים", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Note> notes = new ArrayList<>();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Note note = doc.toObject(Note.class);
                            note.setId(doc.getId());
                            notes.add(note);
                        }
                    }
                    noteAdapter.setNotes(notes);
                });
    }

    private void showAddNoteDialog() {
        EditText input = new EditText(this);
        input.setHint("כתוב את הפתק שלך כאן...");
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);

        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);

        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.leftMargin = padding;
        params.rightMargin = padding;
        params.topMargin = padding;
        params.bottomMargin = padding;
        input.setLayoutParams(params);
        container.addView(input);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("פתק חדש")
                .setView(container)
                .setPositiveButton("שמור", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        saveNoteToFirestore(text);
                    } else {
                        Toast.makeText(NotesActivity.this, "הפתק ריק", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    // Show a dialog pre-filled with the old note content to allow editing
    private void showEditNoteDialog(Note note) {
        EditText input = new EditText(this);
        input.setText(note.getContent());
        input.setSelection(input.getText().length()); // Focus cursor at the end
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);

        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);

        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.leftMargin = padding;
        params.rightMargin = padding;
        params.topMargin = padding;
        params.bottomMargin = padding;
        input.setLayoutParams(params);
        container.addView(input);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("ערוך פתק")
                .setView(container)
                .setPositiveButton("עדכן", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        updateNoteInFirestore(note, text);
                    } else {
                        Toast.makeText(NotesActivity.this, "הפתק לא יכול להיות ריק", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void saveNoteToFirestore(String text) {
        if (userId == null) return;

        Note note = new Note(text, System.currentTimeMillis());
        db.collection("users").document(userId).collection("notes")
                .add(note)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "הפתק נשמר בהצלחה!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.w("NotesActivity", "Error adding note", e);
                    Toast.makeText(this, "שגיאה בשמירת הפתק", Toast.LENGTH_SHORT).show();
                });
    }

    // Update note content in Firestore
    private void updateNoteInFirestore(Note note, String newText) {
        if (userId == null || note.getId() == null) return;

        db.collection("users").document(userId).collection("notes")
                .document(note.getId())
                .update("content", newText, "timestamp", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "הפתק עודכן בהצלחה!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.w("NotesActivity", "Error updating note", e);
                    Toast.makeText(this, "שגיאה בעדכון הפתק", Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteNoteFromFirestore(Note note) {
        if (userId == null || note.getId() == null) return;

        db.collection("users").document(userId).collection("notes")
                .document(note.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "הפתק נמחק בהצלחה!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.w("NotesActivity", "Error deleting note", e);
                    Toast.makeText(this, "שגיאה במחיקת הפתק", Toast.LENGTH_SHORT).show();
                });
    }
}
