package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class AddMovieActivity extends AppCompatActivity {

    EditText edtTitle;
    TextView Type, Genre;
    RatingBar ratingBar;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        edtTitle = findViewById(R.id.edtTitle);
        Type = findViewById(R.id.Type);
        Genre = findViewById(R.id.Genre);
        ratingBar = findViewById(R.id.ratingBar);
        btnSave = findViewById(R.id.btnSave);
        Type.setOnClickListener(v -> showTypeDialog());
        Genre.setOnClickListener(v -> showGenreDialog());



        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString();
            String type = Type.getText().toString().replace("סוג: ", "");
            String genre = Genre.getText().toString().replace("ז׳אנר: ", "");
            float rating = ratingBar.getRating();

            Intent intent = new Intent();
            intent.putExtra("title", title);
            intent.putExtra("type", type);
            intent.putExtra("genre", genre);
            intent.putExtra("rating", rating);

            setResult(RESULT_OK, intent);
            finish();
        });
    }

    private void showTypeDialog() {
        String[] types = {"סרט", "סדרה"};

        new AlertDialog.Builder(this)
                .setTitle("בחר סוג")
                .setItems(types, (dialog, which) ->
                        Type.setText("סוג: " + types[which])
                )
                .show();
    }

    private void showGenreDialog() {
        String[] genres = {"דרמה", "קומדיה", "אקשן", "מדע בדיוני", "אימה"};

        new AlertDialog.Builder(this)
                .setTitle("בחר ז׳אנר")
                .setItems(genres, (dialog, which) ->
                        Genre.setText("ז׳אנר: " + genres[which])
                )
                .show();
    }
}