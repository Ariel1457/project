package com.example.myapplication;


import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class OpeningScreen extends AppCompatActivity {

    Button btnSignUp, btnLogIn;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_opening_screen);

        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogIn = findViewById(R.id.btnLogIn);

        btnSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(OpeningScreen.this, SignUp.class);
            startActivity(intent);
        });

        btnLogIn.setOnClickListener(v -> {
            Intent intent = new Intent(OpeningScreen.this, LogIn.class);
            startActivity(intent);
        });
    }
}