package com.example.myapplication;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import android.widget.Toast;
import android.widget.EditText;

public class GoOnlineActivity extends AppCompatActivity {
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
        
        EditText edtMessage = findViewById(R.id.edtMessage);
        findViewById(R.id.btnSend).setOnClickListener(v -> {
            if (edtMessage.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "ההודעה ריקה", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "ההודעה נשלחה (הדמיה)", Toast.LENGTH_SHORT).show();
                edtMessage.setText("");
            }
        });
    }
}
