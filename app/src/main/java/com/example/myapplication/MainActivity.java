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
import android.view.MenuItem;
import androidx.annotation.NonNull;

public class MainActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    Button btnAdd;
    ArrayList<Movie> movieList = new ArrayList<>();
    TextView Movie;
    static final int ADD_MOVIE_REQUEST = 1;

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        recyclerView = findViewById(R.id.recyclerViewMovies);
        btnAdd = findViewById(R.id.btnAdd);
        Movie = findViewById(R.id.Movie);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_movies) {
                    // Already here
                } else if (id == R.id.nav_notes) {
                    startActivity(new Intent(MainActivity.this, NotesActivity.class));
                } else if (id == R.id.nav_online) {
                    startActivity(new Intent(MainActivity.this, GoOnlineActivity.class));
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMovieActivity.class);
            startActivityForResult(intent, ADD_MOVIE_REQUEST);
        });

        movieList = new ArrayList<>();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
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
            movieList.add(movie);

            StringBuilder sb = new StringBuilder();
            for (com.example.myapplication.Movie m : movieList) {
                sb.append("שם: ").append(m.getTitle())
                        .append("\nסוג: ").append(m.getType())
                        .append("\nז׳אנר: ").append(m.getGenre())
                        .append("\nדירוג: ").append(m.getRating())
                        .append("\n\n");
            }
            Movie.setText(sb.toString());
        }

    }

}

