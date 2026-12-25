
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import com.shruti.boardlink.R;

public class ProfileActivity extends AppCompatActivity {

    TextInputEditText etProfileName, etProfileEmail,
            etProfileRole, etProfileStatus;

    MaterialButton btnUpdateProfile, btnProfileBack, btnLogout;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etProfileName = findViewById(R.id.etProfileName);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfileRole = findViewById(R.id.etProfileRole);
        etProfileStatus = findViewById(R.id.etProfileStatus);

        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnProfileBack = findViewById(R.id.btnProfileBack);
        btnLogout = findViewById(R.id.btnLogout);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = currentUser.getUid();

        loadProfile();

        btnUpdateProfile.setOnClickListener(v -> updateProfile());

        btnProfileBack.setOnClickListener(v -> finish());
        btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void loadProfile() {

        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        etProfileName.setText(document.getString("fullName"));
                        etProfileEmail.setText(document.getString("email"));
                        etProfileRole.setText(document.getString("role"));
                        etProfileStatus.setText(document.getString("accountStatus"));

                    } else {
                        Toast.makeText(this,
                                "Profile not found",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Failed to load profile: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void updateProfile() {

        String updatedName = etProfileName.getText().toString().trim();

        if (updatedName.isEmpty()) {
            etProfileName.setError("Please enter your name");
            etProfileName.requestFocus();
            return;
        }

        btnUpdateProfile.setEnabled(false);
        btnUpdateProfile.setText("Updating...");

        firestore.collection("users")
                .document(userId)
                .update("fullName", updatedName)
                .addOnSuccessListener(unused -> {

                    btnUpdateProfile.setEnabled(true);
                    btnUpdateProfile.setText("Update Profile");

                    Toast.makeText(this,
                            "Profile updated successfully!",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {

                    btnUpdateProfile.setEnabled(true);
                    btnUpdateProfile.setText("Update Profile");

                    Toast.makeText(this,
                            "Update failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });


    }

    private void logoutUser() {

        firebaseAuth.signOut();

        Toast.makeText(
                ProfileActivity.this,
                "Logged out successfully!",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent(
                ProfileActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

}
