
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shruti.boardlink.R;

public class ForgotPasswordActivity extends AppCompatActivity {

    TextInputEditText etResetEmail;
    MaterialButton btnResetPassword;
    TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Back to Login
        tvBackToLogin.setOnClickListener(v -> {
            finish();
        });

        // Reset Password Button
        btnResetPassword.setOnClickListener(v -> {

            String email = etResetEmail.getText().toString().trim();

            if (email.isEmpty()) {
                etResetEmail.setError("Please enter your email");
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etResetEmail.setError("Enter a valid email address");
                return;
            }

            Toast.makeText(
                    this,
                    "Password reset will be available after Firebase setup.",
                    Toast.LENGTH_LONG
            ).show();
        });
    }
}
