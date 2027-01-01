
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

public class LabStaffDashboardActivity extends AppCompatActivity {

    MaterialButton btnLabAssignedBoards, btnLabReservations,
            btnLabServiceNotices, btnLabProfile, btnLabLogout;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_staff_dashboard);



        // Connect XML buttons
        btnLabAssignedBoards = findViewById(R.id.btnLabAssignedBoards);
        btnLabReservations = findViewById(R.id.btnLabReservations);
        btnLabServiceNotices = findViewById(R.id.btnLabServiceNotices);
        btnLabProfile = findViewById(R.id.btnLabProfile);
        btnLabLogout = findViewById(R.id.btnLabLogout);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Verify Lab Staff access
        checkLabStaffAccess();

        btnLabAssignedBoards.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LabStaffDashboardActivity.this,
                    LabAssignedBoardsActivity.class
            );
            startActivity(intent);
        });

        // Lab Staff Reservations
        btnLabReservations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LabStaffDashboardActivity.this,
                    LabReservationsActivity.class
            );
            startActivity(intent);
        });
        // Service Notices
        btnLabServiceNotices.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LabStaffDashboardActivity.this,
                    ServiceNoticesActivity.class
            );
            startActivity(intent);
        });

        // Profile
        btnLabProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LabStaffDashboardActivity.this,
                    ProfileActivity.class
            );
            startActivity(intent);
        });

        // Logout
        btnLabLogout.setOnClickListener(v -> logoutUser());
    }

    private void checkLabStaffAccess() {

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

                    if (!"lab_staff".equals(role) ||
                            !"active".equals(status)) {

                        firebaseAuth.signOut();

                        Toast.makeText(this,
                                "Access denied. Lab Staff account required.",
                                Toast.LENGTH_LONG).show();

                        openLoginScreen();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to verify Lab Staff access. Check your internet connection.",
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
                LabStaffDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }


}
