
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.shruti.boardlink.R;

public class ForgotPasswordActivity extends AppCompatActivity {

    TextInputEditText etResetEmail;
    MaterialButton btnResetPassword;
    TextView tvBackToLogin;

    FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Connect XML views
        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();

        // Back to Login
        tvBackToLogin.setOnClickListener(v -> finish());

        // Reset Password
        btnResetPassword.setOnClickListener(v -> sendResetEmail());
    }

    private void sendResetEmail() {

        String email = etResetEmail.getText().toString().trim();

        // Validate email
        if (email.isEmpty()) {
            etResetEmail.setError("Please enter your email");
            etResetEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etResetEmail.setError("Enter a valid email address");
            etResetEmail.requestFocus();
            return;
        }

        // Disable button while processing
        btnResetPassword.setEnabled(false);
        btnResetPassword.setText("Sending...");

        // Send Firebase password reset email
        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    btnResetPassword.setEnabled(true);
                    btnResetPassword.setText("Send Reset Link");

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Password reset email sent. Please check your inbox.",
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unable to send reset email.";

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                errorMessage,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
