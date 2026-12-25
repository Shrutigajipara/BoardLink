
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import com.shruti.boardlink.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LabReservationsActivity extends AppCompatActivity {

    private LinearLayout layoutLabReservations;
    private TextView tvLabReservationCount;
    private TextView tvLabReservationsEmpty;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_reservations);

        layoutLabReservations = findViewById(R.id.layoutLabReservations);
        tvLabReservationCount = findViewById(R.id.tvLabReservationCount);
        tvLabReservationsEmpty = findViewById(R.id.tvLabReservationsEmpty);

        MaterialButton btnBack = findViewById(R.id.btnLabReservationsBack);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }

    private void loadReservations() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            openLoginScreen();
            return;
        }

        layoutLabReservations.removeAllViews();
        tvLabReservationsEmpty.setVisibility(View.GONE);
        tvLabReservationCount.setText("Loading reservations...");

        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(userDocument -> {

                    String role = userDocument.getString("role");
                    String accountStatus = userDocument.getString("accountStatus");

                    if (!userDocument.exists()
                            || !"lab_staff".equals(role)
                            || !"active".equals(accountStatus)) {

                        firebaseAuth.signOut();
                        openLoginScreen();
                        return;
                    }

                    loadReservationDocuments();
                })
                .addOnFailureListener(e -> {
                    tvLabReservationCount.setText("Unable to verify account");
                    Toast.makeText(this,
                            "Account error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void loadReservationDocuments() {

        firestore.collection("reservations")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    int total = querySnapshot.size();

                    tvLabReservationCount.setText("Total Reservations: " + total);

                    if (total == 0) {
                        tvLabReservationsEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    for (DocumentSnapshot document : querySnapshot.getDocuments()) {

                        String boardName = document.getString("boardName");
                        String developerId = document.getString("developerId");
                        String purpose = document.getString("purpose");
                        String status = document.getString("status");

                        String dateText = formatDate(document.get("requestedAt"));

                        loadDeveloperDetails(
                                developerId,
                                boardName,
                                purpose,
                                status,
                                dateText
                        );
                    }
                })
                .addOnFailureListener(e -> {
                    tvLabReservationCount.setText("Unable to load reservations");

                    Toast.makeText(this,
                            "Reservation error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void loadDeveloperDetails(
            String developerId,
            String boardName,
            String purpose,
            String status,
            String dateText) {

        if (developerId == null || developerId.trim().isEmpty()) {
            addReservationCard(
                    boardName, "Not available", "Not available",
                    purpose, status, dateText
            );
            return;
        }

        firestore.collection("users")
                .document(developerId)
                .get()
                .addOnSuccessListener(userDocument -> {

                    if (!userDocument.exists()) {
                        addReservationCard(
                                boardName, "User document not found",
                                "User document not found",
                                purpose, status, dateText
                        );
                        return;
                    }

                    String developerName = userDocument.getString("fullName");
                    String developerEmail = userDocument.getString("email");

                    addReservationCard(
                            boardName,
                            developerName,
                            developerEmail,
                            purpose,
                            status,
                            dateText
                    );
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Developer lookup failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    addReservationCard(
                            boardName,
                            "Unable to load",
                            "Unable to load",
                            purpose,
                            status,
                            dateText
                    );
                });
    }

    private void addReservationCard(
            String boardName,
            String developerName,
            String developerEmail,
            String purpose,
            String status,
            String dateText) {

        View card = LayoutInflater.from(this).inflate(
                R.layout.item_lab_reservation,
                layoutLabReservations,
                false
        );

        TextView tvBoard = card.findViewById(R.id.tvLabReservationBoard);
        TextView tvDeveloper = card.findViewById(R.id.tvLabReservationDeveloper);
        TextView tvEmail = card.findViewById(R.id.tvLabReservationEmail);
        TextView tvPurpose = card.findViewById(R.id.tvLabReservationPurpose);
        TextView tvStatus = card.findViewById(R.id.tvLabReservationStatus);
        TextView tvDate = card.findViewById(R.id.tvLabReservationDate);

        tvBoard.setText("Board: " + safe(boardName));
        tvDeveloper.setText("Developer: " + safe(developerName));
        tvEmail.setText("Email: " + safe(developerEmail));
        tvPurpose.setText("Purpose: " + safe(purpose));
        tvStatus.setText("Status: " + safe(status));
        tvDate.setText("Requested Date: " + safe(dateText));

        layoutLabReservations.addView(card);
    }

    private String formatDate(Object value) {

        if (value instanceof com.google.firebase.Timestamp) {
            Date date = ((com.google.firebase.Timestamp) value).toDate();

            return new SimpleDateFormat(
                    "dd-MM-yyyy",
                    Locale.getDefault()
            ).format(date);
        }

        if (value instanceof Date) {
            return new SimpleDateFormat(
                    "dd-MM-yyyy",
                    Locale.getDefault()
            ).format((Date) value);
        }

        return value == null ? "Not available" : value.toString();
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not available" : value;
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                LabReservationsActivity.this,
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
