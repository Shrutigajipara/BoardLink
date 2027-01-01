
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;
import com.shruti.boardlink.adapters.MyReservationAdapter;

import java.util.ArrayList;
import java.util.Locale;

public class MyReservationsActivity extends AppCompatActivity {

    private TextView tvReservationsCount;
    private TextView tvReservationsEmpty;
    private RecyclerView rvMyReservations;
    private EditText etReservationSearch;
    private Spinner spReservationStatusFilter;

    private ArrayList<QueryDocumentSnapshot> allReservationList;
    private ArrayList<QueryDocumentSnapshot> reservationList;

    private String searchText = "";
    private String selectedStatus = "All";

    private FirebaseFirestore firestore;
    private MyReservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        // Connect XML views
        tvReservationsCount = findViewById(R.id.tvReservationsCount);
        tvReservationsEmpty = findViewById(R.id.tvReservationsEmpty);
        rvMyReservations = findViewById(R.id.rvMyReservations);

        etReservationSearch = findViewById(R.id.etReservationSearch);
        spReservationStatusFilter = findViewById(R.id.spReservationStatusFilter);

        // Initialize Firebase
        firestore = FirebaseFirestore.getInstance();

        // Initialize lists
        allReservationList = new ArrayList<>();
        reservationList = new ArrayList<>();

        // Setup RecyclerView
        rvMyReservations.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Initialize XML-based adapter
        adapter = new MyReservationAdapter(reservationList);
        rvMyReservations.setAdapter(adapter);

        // Setup search and filter
        setupStatusFilter();
        setupSearch();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }

    private void loadReservations() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            redirectToLogin("Please log in again.");
            return;
        }

        firestore.collection("reservations")
                .whereEqualTo("developerId", user.getUid())
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    allReservationList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        allReservationList.add(document);
                    }

                    applyFilters();

                })
                .addOnFailureListener(e -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (e instanceof FirebaseFirestoreException
                            && ((FirebaseFirestoreException) e).getCode()
                            == FirebaseFirestoreException.Code.PERMISSION_DENIED) {

                        // The account no longer has permission to access reservations.
                        redirectToLogin(
                                "Your account is disabled. Contact the administrator."
                        );

                    } else {

                        Toast.makeText(
                                MyReservationsActivity.this,
                                "Unable to load reservations. Please try again.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void redirectToLogin(String message) {

        // Sign out the currently authenticated Firebase user
        FirebaseAuth.getInstance().signOut();

        // Clear existing reservation data
        if (allReservationList != null) {
            allReservationList.clear();
        }

        if (reservationList != null) {
            reservationList.clear();
        }

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();

        // Return to LoginActivity and clear previous screens
        Intent intent = new Intent(
                MyReservationsActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void setupSearch() {

        etReservationSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                searchText = s.toString()
                        .trim()
                        .toLowerCase(Locale.ROOT);

                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupStatusFilter() {

        String[] statuses = {
                "All",
                "Pending",
                "Approved",
                "Rejected",
                "Completed"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spReservationStatusFilter.setAdapter(spinnerAdapter);

        spReservationStatusFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        selectedStatus = statuses[position];
                        applyFilters();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void applyFilters() {

        if (reservationList == null || allReservationList == null
                || adapter == null) {
            return;
        }

        reservationList.clear();

        for (QueryDocumentSnapshot document : allReservationList) {

            String boardName = document.getString("boardName");
            String purpose = document.getString("purpose");
            String status = document.getString("status");

            if (boardName == null) boardName = "";
            if (purpose == null) purpose = "";
            if (status == null) status = "";

            boardName = boardName.toLowerCase(Locale.ROOT);
            purpose = purpose.toLowerCase(Locale.ROOT);
            status = status.toLowerCase(Locale.ROOT);

            boolean matchesSearch =
                    boardName.contains(searchText)
                            || purpose.contains(searchText);

            boolean matchesStatus =
                    selectedStatus.equalsIgnoreCase("All")
                            || status.equalsIgnoreCase(selectedStatus);

            if (matchesSearch && matchesStatus) {
                reservationList.add(document);
            }
        }

        tvReservationsCount.setText(
                "My Requests (" + reservationList.size() + ")"
        );

        if (reservationList.isEmpty()) {
            tvReservationsEmpty.setVisibility(View.VISIBLE);
            rvMyReservations.setVisibility(View.GONE);
        } else {
            tvReservationsEmpty.setVisibility(View.GONE);
            rvMyReservations.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }
}
