package com.example.pawcare;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

/**
 * LoginActivity — Firebase email/password authentication.
 * Follows Practical 07 login pattern (EditText, Button, validation)
 * but uses Firebase Auth instead of hardcoded credentials.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvError, tvGoRegister;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialise Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Wire up views (Practical 01 & 02 pattern — findViewById)
        etEmail      = findViewById(R.id.etEmail);
        etPassword   = findViewById(R.id.etPassword);
        btnLogin     = findViewById(R.id.btnLogin);
        tvError      = findViewById(R.id.tvError);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        // Login button click (Practical 02 pattern — onClick)
        btnLogin.setOnClickListener(v -> attemptLogin());

        // Navigate to Register (Practical 05 pattern — Intent)
        tvGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Input validation (Practical 07 pattern — check empty fields)
        if (TextUtils.isEmpty(email)) {
            tvError.setText("Please enter your email");
            tvError.setVisibility(View.VISIBLE);
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tvError.setText("Please enter your password");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        tvError.setVisibility(View.GONE);
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Firebase sign in
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnLogin.setEnabled(true);
                    btnLogin.setText(R.string.btn_login);

                    if (task.isSuccessful()) {
                        // Login successful → go to HomeActivity
                        Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        finish();
                    } else {
                        // Show error
                        tvError.setText("Login failed. Check your email and password.");
                        tvError.setVisibility(View.VISIBLE);
                    }
                });
    }
}
