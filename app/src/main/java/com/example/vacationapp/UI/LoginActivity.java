package com.example.vacationapp.UI;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.appcompat.app.AppCompatActivity;
import com.example.vacationapp.R;
import com.example.vacationapp.database.*;
import com.example.vacationapp.entities.UserProfile;

public class LoginActivity extends BaseActivity {
    private EditText etName, etEmail;
    private VacationRepository repo;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        repo = new VacationRepository(getApplication());

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        Button btn = findViewById(R.id.btnLogin);

        btn.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || !email.contains("@")) {
                Toast.makeText(this, "Enter a valid name and email", Toast.LENGTH_SHORT).show();
                return;
            }

            repo.signInOrCreateAsync(name, email, profile -> {
                if (profile != null) {
                    Toast.makeText(this, "Welcome, " + profile.name + "!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Sign-in failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override protected void onResume() {
        super.onResume();
        // skip if already logged in
        repo.currentUserAsync(p -> {
            if (p != null) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });
    }
}
