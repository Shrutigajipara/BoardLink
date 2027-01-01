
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

import android.widget.TextView;

public class DeveloperDashboardActivity extends AppCompatActivity {

    TextView tvDeveloperName;

    MaterialButton btnMyBoards, btnReservations,
            btnServiceNotices, btnDeveloperProfile,
            btnDeveloperLogout;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_dashboard);


        tvDeveloperName = findViewById(R.id.tvDeveloperName);

        btnMyBoards = findViewById(R.id.btnMyBoards);
        btnReservations = findViewById(R.id.btnReservations);
        btnServiceNotices = findViewById(R.id.btnServiceNotices);
        btnDeveloperProfile = findViewById(R.id.btnDeveloperProfile);
        btnDeveloperLogout = findViewById(R.id.btnDeveloperLogout);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        loadDeveloperName();

        btnMyBoards.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DeveloperDashboardActivity.this,
                    DeveloperBoardsActivity.class
            );
            startActivity(intent);
        });

        btnReservations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DeveloperDashboardActivity.this,
                    MyReservationsActivity.class
            );
            startActivity(intent);
        });

        btnServiceNotices.setOnClickListener(v -> {
            startActivity(new Intent(
                    DeveloperDashboardActivity.this,
                    ServiceNoticesActivity.class
            ));
        });

        btnDeveloperProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DeveloperDashboardActivity.this,
                    ProfileActivity.class
            );
            startActivity(intent);
        });

        btnDeveloperLogout.setOnClickListener(v -> logoutUser());
    }

    private void loadDeveloperName() {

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

                    if (document.exists()) {
                        String name = document.getString("fullName");

                        if (name != null) {
                            tvDeveloperName.setText("Welcome, " + name);
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Unable to load profile",
                                Toast.LENGTH_SHORT).show());
    }

    private void showMessage(String feature) {
        Toast.makeText(this,
                feature + " will be available soon",
                Toast.LENGTH_SHORT).show();
    }

    private void logoutUser() {

        firebaseAuth.signOut();

        Intent intent = new Intent(
                DeveloperDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                DeveloperDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }


}
