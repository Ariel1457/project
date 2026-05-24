package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * SignUp Activity handles the creation of a new user account using Firebase Authentication.
 * After a successful account creation, it automatically generates a matching user profile
 * in Firestore under the "users" collection, identifying whether the user holds administrative roles.
 */
public class SignUp extends AppCompatActivity {

    EditText Email, Password;
    Button btnSignUp;
    FirebaseAuth abc;

    /**
     * Initializes the Sign-Up screen layout, sets up the Firebase Authentication instance,
     * and listens for clicks on the Sign-Up button to begin input validation and registration.
     * @param savedInstanceState A Bundle containing the activity's previously frozen state, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        Email = findViewById(R.id.Email);
        Password = findViewById(R.id.Password);
        btnSignUp = findViewById(R.id.btnSignUp);

        abc = FirebaseAuth.getInstance();

        btnSignUp.setOnClickListener(v -> {
            String email = Email.getText().toString().trim();
            String password = Password.getText().toString().trim();

            if(email.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "אנא מלא את כל השדות", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create Firebase Auth credentials
            abc.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if(task.isSuccessful() && task.getResult() != null && task.getResult().getUser() != null){
                            Toast.makeText(this, "נרשמת בהצלחה!", Toast.LENGTH_SHORT).show();
                            
                            // Initialize Firestore and save user role
                            String uid = task.getResult().getUser().getUid();
                            FirebaseFirestore db = FirebaseFirestore.getInstance();
                            
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("email", email);
                            // Assigns admin status if the email address contains the substring 'admin'
                            userData.put("isAdmin", email.toLowerCase().contains("admin"));
                            
                            db.collection("users").document(uid)
                                    .set(userData)
                                    .addOnCompleteListener(dbTask -> {
                                        // Navigate to Main Screen regardless of Firestore database outcome
                                        Intent intent = new Intent(SignUp.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();
                                    });
                        } else {
                            Toast.makeText(this, "שגיאה בהרשמה: " + (task.getException() != null ? task.getException().getMessage() : "שגיאה לא ידועה"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}