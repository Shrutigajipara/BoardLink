
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shruti.boardlink.R;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    TextInputEditText etFullName, etEmail, etPassword, etConfirmPassword;
    MaterialButton btnSignUp;
    TextView tvLogin;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Connect XML views
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvLogin = findViewById(R.id.tvLogin);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Sign Up button
        btnSignUp.setOnClickListener(v -> registerUser());

        // Navigate to Login
        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    SignUpActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {

        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword =
                etConfirmPassword.getText().toString().trim();

        // Validate Full Name
        if (fullName.isEmpty()) {
            etFullName.setError("Please enter your full name");
            etFullName.requestFocus();
            return;
        }

        // Validate Email
        if (email.isEmpty()) {
            etEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        // Validate Password
        if (password.isEmpty()) {
            etPassword.setError("Please enter a password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // Confirm Password
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        // Prevent multiple clicks
        btnSignUp.setEnabled(false);
        btnSignUp.setText("Creating Account...");

        // Create account in Firebase Authentication
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String userId = firebaseAuth.getCurrentUser().getUid();

                        // Prepare user details for Firestore
                        Map<String, Object> user = new HashMap<>();
                        user.put("uid", userId);
                        user.put("fullName", fullName);
                        user.put("email", email);
                        user.put("role", "developer");
                        user.put("accountStatus", "active");
                        user.put("createdAt", FieldValue.serverTimestamp());

                        // Save user details
                        firestore.collection("users")
                                .document(userId)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            SignUpActivity.this,
                                            "Account created successfully!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    startActivity(new Intent(
                                            SignUpActivity.this,
                                            LoginActivity.class
                                    ));

                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(
                                            SignUpActivity.this,
                                            "Account created, but profile could not be saved: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();

                                    btnSignUp.setEnabled(true);
                                    btnSignUp.setText("Create Account");
                                });

                    } else {

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";

                        Toast.makeText(
                                SignUpActivity.this,
                                errorMessage,
                                Toast.LENGTH_LONG
                        ).show();

                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Create Account");
                    }
                });
    }
}
