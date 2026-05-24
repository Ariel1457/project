package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.widget.TextView;

import java.util.ArrayList;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.appbar.MaterialToolbar;
import androidx.core.view.GravityCompat;
import android.view.Gravity;
import android.widget.ImageButton;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class MainActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    Button btnAdd;
    ArrayList<Movie> movieList = new ArrayList<>();
    TextView movieTextView;
    static final int ADD_MOVIE_REQUEST = 1;

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        
        if (currentUser != null) {
            userId = currentUser.getUid();
        } else {
            // User is not logged in, redirect to login
            startActivity(new Intent(this, OpeningScreen.class));
            finish();
            return;
        }
        
        recyclerView = findViewById(R.id.recyclerViewMovies);
        btnAdd = findViewById(R.id.btnAdd);
        //  Uses the new variable name
        movieTextView = findViewById(R.id.Movie);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        //  Hook up the custom hamburger menu button to open the drawer from the left
        ImageButton btnMenuToggle = findViewById(R.id.btnMenuToggle);
        btnMenuToggle.setOnClickListener(v -> drawerLayout.openDrawer(Gravity.LEFT));

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_movies) {
                } else if (id == R.id.nav_notes) {
                    startActivity(new Intent(MainActivity.this, NotesActivity.class));
                } else if (id == R.id.nav_online) {
                    startActivity(new Intent(MainActivity.this, GoOnlineActivity.class));
                } else if (id == R.id.nav_logout) {
                    //  Handle logout from the side menu
                    mAuth.signOut();
                    startActivity(new Intent(MainActivity.this, OpeningScreen.class));
                    finish();
                }
                drawerLayout.closeDrawer(Gravity.LEFT);
                return true;
            }
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMovieActivity.class);
            startActivityForResult(intent, ADD_MOVIE_REQUEST);
        });

        movieList = new ArrayList<>();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        //Load movies for the logged-in user from Firestore
        loadUserMovies();
    }

    // Helper method to fetch movies from Firestore
    private void loadUserMovies() {
        if (userId == null) return;

        db.collection("users").document(userId).collection("movies")
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    movieList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        Movie movie = document.toObject(Movie.class);
                        movieList.add(movie);
                    }
                    updateMoviesDisplay();
                } else {
                    Log.w("MainActivity", "Error getting documents.", task.getException());
                    Toast.makeText(MainActivity.this, "שגיאה בטעינת סרטים", Toast.LENGTH_SHORT).show();
                }
            });
    }

    // Helper method to update the TextView showing movies
    private void updateMoviesDisplay() {
        if (movieList.isEmpty()) {
            //  If the list is empty, restore the default text so it doesn't disappear
            movieTextView.setText("כאן יופיעו הסרטים שלך");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Movie m : movieList) {
            // Added quotation marks around the values as requested
            sb.append("שם: \"").append(m.getTitle()).append("\"")
                    .append("\nסוג: \"").append(m.getType()).append("\"")
                    .append("\nז׳אנר: \"").append(m.getGenre()).append("\"")
                    .append("\nדירוג: ").append(m.getRating())
                    .append("\n\n");
        }
        //  Call setText on the actual TextView variable, not the Movie class!
        movieTextView.setText(sb.toString());
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(Gravity.LEFT)) {
            drawerLayout.closeDrawer(Gravity.LEFT);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


        if (requestCode == ADD_MOVIE_REQUEST && resultCode == RESULT_OK) {
            String title = data.getStringExtra("title");
            String type = data.getStringExtra("type");
            String genre = data.getStringExtra("genre");
            float rating = data.getFloatExtra("rating", 0);

            com.example.myapplication.Movie movie = new com.example.myapplication.Movie(title, type, genre, rating);
            
            // Save the newly added movie to Firestore under the user's document
            if (userId != null) {
                movieList.add(movie);
                updateMoviesDisplay();

                db.collection("users").document(userId).collection("movies")
                        .add(movie)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(this, "נשמר בהצלחה במסד הנתונים!", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Log.w("MainActivity", "Error adding document", e);
                            Toast.makeText(this, "שגיאה בשמירה", Toast.LENGTH_SHORT).show();
                        });
            } else {
                // Fallback if not logged in (shouldn't happen with our check)
                movieList.add(movie);
                updateMoviesDisplay();
            }
        }

    }


}

