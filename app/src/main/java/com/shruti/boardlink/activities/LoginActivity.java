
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
import com.google.firebase.firestore.FirebaseFirestore;

import com.shruti.boardlink.R;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText etEmail, etPassword;
    MaterialButton btnLogin;

    TextView tvCreateAccount, tvForgotPassword;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        tvCreateAccount = findViewById(R.id.tvCreateAccount);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnLogin.setOnClickListener(v -> loginUser());

        tvCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(
                    LoginActivity.this,
                    SignUpActivity.class
            ));
        });

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(
                    LoginActivity.this,
                    ForgotPasswordActivity.class
            ));
        });
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String userId = firebaseAuth.getCurrentUser().getUid();

                        firestore.collection("users")
                                .document(userId)
                                .get()
                                .addOnSuccessListener(document -> {

                                    if (!document.exists()) {
                                        handleLoginError(
                                                "User profile not found in Firestore."
                                        );
                                        return;
                                    }

                                    String accountStatus =
                                            document.getString("accountStatus");

                                    String role = document.getString("role");

                                    if (!"active".equals(accountStatus)) {
                                        handleLoginError(
                                                "Your account is disabled. Contact the administrator."
                                        );
                                        return;
                                    }

                                    if (role == null || role.isEmpty()) {
                                        handleLoginError(
                                                "User role not found. Contact the administrator."
                                        );
                                        return;
                                    }

                                    openRoleDashboard(role);
                                })
                                .addOnFailureListener(e ->
                                        handleLoginError(
                                                "Unable to load user profile: "
                                                        + e.getMessage()
                                        ));

                    } else {

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed. Please try again.";

                        resetLoginButton();

                        Toast.makeText(
                                LoginActivity.this,
                                errorMessage,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void openRoleDashboard(String role) {

        Intent intent;

        switch (role) {

            case "admin":
                intent = new Intent(
                        LoginActivity.this,
                        AdminDashboardActivity.class
                );
                break;

            case "developer":
                intent = new Intent(
                        LoginActivity.this,
                        DeveloperDashboardActivity.class
                );
                break;

            case "lab_staff":
                intent = new Intent(
                        LoginActivity.this,
                        LabStaffDashboardActivity.class
                );
                break;

            default:
                handleLoginError("Invalid or unsupported user role.");
                return;
        }

        Toast.makeText(
                LoginActivity.this,
                "Login successful!",
                Toast.LENGTH_SHORT
        ).show();

        startActivity(intent);
        finish();
    }

    private void handleLoginError(String message) {

        firebaseAuth.signOut();

        Toast.makeText(
                LoginActivity.this,
                message,
                Toast.LENGTH_LONG
        ).show();

        resetLoginButton();
    }

    private void resetLoginButton() {

        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
    }
}
