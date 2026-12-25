
package com.shruti.boardlink;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import com.shruti.boardlink.activities.AdminDashboardActivity;
import com.shruti.boardlink.activities.DeveloperDashboardActivity;
import com.shruti.boardlink.activities.LabStaffDashboardActivity;
import com.shruti.boardlink.activities.LoginActivity;

public class MainActivity extends AppCompatActivity {

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkLoginSession();
        }, 3000);
    }

    private void checkLoginSession() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        // No logged-in user
        if (currentUser == null) {
            openLoginScreen();
            return;
        }

        String userId = currentUser.getUid();

        // Fetch user profile from Firestore
        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        firebaseAuth.signOut();
                        openLoginScreen();
                        return;
                    }

                    String accountStatus =
                            document.getString("accountStatus");

                    String role = document.getString("role");

                    // Verify account status and role
                    if (!"active".equals(accountStatus)
                            || role == null
                            || role.isEmpty()) {

                        firebaseAuth.signOut();
                        openLoginScreen();
                        return;
                    }

                    // Open dashboard according to role
                    openRoleDashboard(role);
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            MainActivity.this,
                            "Unable to check login session. Please try again.",
                            Toast.LENGTH_LONG
                    ).show();

                    openLoginScreen();
                });
    }

    private void openRoleDashboard(String role) {

        Intent intent;

        switch (role) {

            case "admin":
                intent = new Intent(
                        MainActivity.this,
                        AdminDashboardActivity.class
                );
                break;

            case "developer":
                intent = new Intent(
                        MainActivity.this,
                        DeveloperDashboardActivity.class
                );
                break;

            case "lab_staff":
                intent = new Intent(
                        MainActivity.this,
                        LabStaffDashboardActivity.class
                );
                break;

            default:
                firebaseAuth.signOut();
                openLoginScreen();
                return;
        }

        startActivity(intent);
        finish();
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                MainActivity.this,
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
