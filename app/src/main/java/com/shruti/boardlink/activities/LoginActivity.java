
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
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

    TextView tvCreateAccount, tvForgotPassword, tvLoginError;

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
        tvLoginError = findViewById(R.id.tvLoginError);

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

        hideLoginError();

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

                        if (firebaseAuth.getCurrentUser() == null) {
                            handleLoginError(
                                    "Unable to verify your account. Please try again."
                            );
                            return;
                        }

                        String userId = firebaseAuth.getCurrentUser().getUid();

                        firestore.collection("users")
                                .document(userId)
                                .get()
                                .addOnSuccessListener(document -> {

                                    if (!document.exists()) {
                                        handleLoginError(
                                                "Your user profile could not be found. Please contact the administrator."
                                        );
                                        return;
                                    }

                                    String accountStatus =
                                            document.getString("accountStatus");

                                    String role = document.getString("role");

                                    if (!"active".equals(accountStatus)) {
                                        handleLoginError(
                                                "Your account has been disabled. Please contact the administrator."
                                        );
                                        return;
                                    }

                                    if (role == null || role.isEmpty()) {
                                        handleLoginError(
                                                "Your account role could not be verified. Please contact the administrator."
                                        );
                                        return;
                                    }

                                    openRoleDashboard(role);
                                })
                                .addOnFailureListener(e -> {

                                    handleLoginError(
                                            "We couldn't verify your account. Please check your internet connection and try again."
                                    );
                                });

                    } else {

                        String errorMessage = getFriendlyAuthError(
                                task.getException()
                        );

                        handleLoginError(errorMessage);
                    }
                });
    }

    private String getFriendlyAuthError(Exception exception) {

        if (exception == null) {
            return "Login failed. Please try again.";
        }

        String error = exception.getMessage();

        if (error == null) {
            return "Login failed. Please try again.";
        }

        String lowerError = error.toLowerCase();

        if (lowerError.contains("no user record")
                || lowerError.contains("user not found")
                || lowerError.contains("invalid login credentials")
                || lowerError.contains("password is invalid")) {

            return "Incorrect email or password. Please try again.";
        }

        if (lowerError.contains("network")) {
            return "Network error. Please check your internet connection.";
        }

        if (lowerError.contains("too many requests")) {
            return "Too many login attempts. Please try again later.";
        }

        return "Unable to log in. Please check your details and try again.";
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

        resetLoginButton();

        showLoginError(message);
    }

    private void showLoginError(String message) {

        tvLoginError.setText(message);
        tvLoginError.setVisibility(View.VISIBLE);
    }

    private void hideLoginError() {

        tvLoginError.setText("");
        tvLoginError.setVisibility(View.GONE);
    }

    private void resetLoginButton() {

        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
    }
}
