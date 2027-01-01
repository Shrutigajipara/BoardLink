
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import com.shruti.boardlink.R;

public class AdminDashboardActivity extends AppCompatActivity {

    MaterialButton btnManageUsers, btnManageBoards,
            btnAdminReservations, btnManageServiceNotices,
            btnAdminProfile, btnAdminLogout, btnManageBoardFamilies;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);


        // Connect XML buttons
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageBoards = findViewById(R.id.btnManageBoards);
        btnAdminReservations = findViewById(R.id.btnAdminReservations);
        btnManageServiceNotices = findViewById(R.id.btnManageServiceNotices);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);
        btnManageBoardFamilies = findViewById(R.id.btnManageBoardFamilies);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Verify admin access
        checkAdminAccess();

        // Manage Users
        btnManageUsers.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageUsersActivity.class
            );
            startActivity(intent);
        });


        // Manage Boards
        btnManageBoards.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageBoardsActivity.class
            );
            startActivity(intent);
        });

        // Manage Board Families
        btnManageBoardFamilies.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageBoardFamiliesActivity.class
            );
            startActivity(intent);
        });

        // Reservations
        btnAdminReservations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageReservationsActivity.class
            );
            startActivity(intent);
        });

        // Service Notices
        btnManageServiceNotices.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageServiceNoticesActivity.class
            );
            startActivity(intent);
        });

        // Profile
        btnAdminProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ProfileActivity.class
            );
            startActivity(intent);
        });

        // Logout
        btnAdminLogout.setOnClickListener(v -> logoutUser());
    }

    private void checkAdminAccess() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            openLoginScreen();
            return;
        }

        String userId = currentUser.getUid();

        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        firebaseAuth.signOut();
                        openLoginScreen();
                        return;
                    }

                    String role = document.getString("role");
                    String status = document.getString("accountStatus");

                    if (!"admin".equals(role) ||
                            !"active".equals(status)) {

                        firebaseAuth.signOut();

                        Toast.makeText(this,
                                "Access denied. Admin account required.",
                                Toast.LENGTH_LONG).show();

                        openLoginScreen();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to verify admin access. Check your internet connection.",
                            Toast.LENGTH_LONG).show();

                    finish();
                });
    }

    private void showMessage(String feature) {

        Toast.makeText(this,
                feature + " will be available soon",
                Toast.LENGTH_SHORT).show();
    }

    private void logoutUser() {

        firebaseAuth.signOut();

        Toast.makeText(this,
                "Logged out successfully!",
                Toast.LENGTH_SHORT).show();

        openLoginScreen();
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                AdminDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

}
