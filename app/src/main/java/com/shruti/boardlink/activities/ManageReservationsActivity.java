
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.shruti.boardlink.R;
import com.shruti.boardlink.adapters.ReservationAdapter;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ManageReservationsActivity extends AppCompatActivity {

    private TextView tvReservationsCount, tvReservationsEmpty;
    private RecyclerView rvAdminReservations;

    private FirebaseFirestore firestore;

    private ArrayList<QueryDocumentSnapshot> reservationList;

    private EditText etReservationSearch;
    private Spinner spReservationStatusFilter;

    private ArrayList<QueryDocumentSnapshot> allReservationList;

    private HashMap<String, String> developerSearchData;
    private String selectedStatus = "All";
    private String searchText = "";
    private ReservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_reservations);

        tvReservationsCount = findViewById(R.id.tvAdminReservationsCount);
        tvReservationsEmpty = findViewById(R.id.tvAdminReservationsEmpty);
        rvAdminReservations = findViewById(R.id.rvAdminReservations);

        etReservationSearch = findViewById(R.id.etReservationSearch);
        spReservationStatusFilter = findViewById(R.id.spReservationStatusFilter);

        firestore = FirebaseFirestore.getInstance();

        reservationList = new ArrayList<>();
        allReservationList = new ArrayList<>();
        developerSearchData = new HashMap<>();

        rvAdminReservations.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new ReservationAdapter(
                reservationList,
                firestore,
                this::confirmStatusChange
        );

        rvAdminReservations.setAdapter(adapter);

        setupStatusFilter();
        setupSearch();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }

    private void loadReservations() {

        firestore.collection("reservations")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    allReservationList.clear();
                    developerSearchData.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        allReservationList.add(document);
                    }

                    firestore.collection("users")
                            .get()
                            .addOnSuccessListener(usersSnapshot -> {

                                for (DocumentSnapshot user : usersSnapshot) {

                                    String fullName = user.getString("fullName");
                                    String email = user.getString("email");

                                    String searchData =
                                            (fullName == null ? "" : fullName)
                                                    + " "
                                                    + (email == null ? "" : email);

                                    developerSearchData.put(
                                            user.getId(),
                                            searchData.toLowerCase(Locale.ROOT)
                                    );
                                }

                                applyFilters();
                            })
                            .addOnFailureListener(e -> {

                                Toast.makeText(
                                        this,
                                        "Unable to load developer details: "
                                                + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();

                                applyFilters();
                            });

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to load reservations: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }
    private void confirmStatusChange(
            String reservationId, String newStatus) {

        new AlertDialog.Builder(this)
                .setTitle("Update Reservation")
                .setMessage(
                        "Are you sure you want to mark this reservation as "
                                + newStatus + "?"
                )
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .setPositiveButton("Confirm", (dialog, which) -> {

                    if ("approved".equals(newStatus)) {
                        approveReservationAndCreateWorkspace(reservationId);
                    } else {
                        updateReservationStatus(reservationId, newStatus);
                    }

                })
                .show();
    }

    // Approve reservation and automatically create its workspace.
    private void approveReservationAndCreateWorkspace(String reservationId) {

        firestore.collection("users")
                .whereEqualTo("role", "lab_staff")
                .get()
                .addOnSuccessListener(usersSnapshot -> {

                    ArrayList<DocumentSnapshot> activeStaffList =
                            new ArrayList<>();

                    for (DocumentSnapshot user : usersSnapshot) {

                        String accountStatus =
                                user.getString("accountStatus");

                        if ("active".equalsIgnoreCase(accountStatus)) {
                            activeStaffList.add(user);
                        }
                    }

                    if (activeStaffList.isEmpty()) {
                        Toast.makeText(
                                this,
                                "No active Lab Staff account found.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (activeStaffList.size() > 1) {
                        Toast.makeText(
                                this,
                                "Multiple active Lab Staff accounts found. "
                                        + "Please check user records.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    String labStaffId =
                            activeStaffList.get(0).getId();

                    createWorkspaceForReservation(
                            reservationId,
                            labStaffId
                    );

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to find active Lab Staff: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void createWorkspaceForReservation(
            String reservationId, String labStaffId) {

        DocumentReference reservationRef =
                firestore.collection("reservations")
                        .document(reservationId);

        reservationRef.get()
                .addOnSuccessListener(reservation -> {

                    if (!reservation.exists()) {
                        Toast.makeText(
                                this,
                                "Reservation not found.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    String boardId = reservation.getString("boardId");

                    if (boardId == null || boardId.trim().isEmpty()) {
                        Toast.makeText(
                                this,
                                "Board ID is missing in this reservation.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    String boardName = reservation.getString("boardName");
                    String developerId = reservation.getString("developerId");

                    DocumentReference boardRef =
                            firestore.collection("boards")
                                    .document(boardId);

                    DocumentReference staffRef =
                            firestore.collection("users")
                                    .document(labStaffId);

                    // Use reservation ID to prevent duplicate workspaces.
                    DocumentReference workspaceRef =
                            firestore.collection("workspaces")
                                    .document(reservationId);

                    firestore.runTransaction(transaction -> {

                        DocumentSnapshot currentReservation =
                                transaction.get(reservationRef);

                        DocumentSnapshot board =
                                transaction.get(boardRef);

                        DocumentSnapshot staff =
                                transaction.get(staffRef);

                        DocumentSnapshot existingWorkspace =
                                transaction.get(workspaceRef);

                        if (!currentReservation.exists()) {
                            throw new IllegalStateException(
                                    "Reservation no longer exists."
                            );
                        }

                        if (!board.exists()) {
                            throw new IllegalStateException(
                                    "Reserved board does not exist."
                            );
                        }

                        if (!staff.exists()
                                || !"lab_staff".equalsIgnoreCase(
                                staff.getString("role"))
                                || !"active".equalsIgnoreCase(
                                staff.getString("accountStatus"))) {

                            throw new IllegalStateException(
                                    "Assigned Lab Staff account is not active."
                            );
                        }

                        String currentBoardName =
                                board.getString("boardName");

                        if (currentBoardName == null) {
                            currentBoardName = boardName;
                        }

                        String rackLocation =
                                board.getString("rackLocation");

                        if (rackLocation == null) {
                            rackLocation = "Not assigned";
                        }

                        // Create only when this reservation has no workspace.
                        if (!existingWorkspace.exists()) {

                            Map<String, Object> workspaceData =
                                    new HashMap<>();

                            workspaceData.put(
                                    "workspaceName",
                                    (currentBoardName == null
                                            ? "Board"
                                            : currentBoardName)
                                            + " Workspace"
                            );

                            workspaceData.put("boardId", boardId);
                            workspaceData.put("labStaffId", labStaffId);
                            workspaceData.put("status", "assigned");
                            workspaceData.put("rackLocation", rackLocation);
                            workspaceData.put("accessType", "remote");
                            workspaceData.put(
                                    "reservationId",
                                    reservationId
                            );

                            if (developerId != null) {
                                workspaceData.put(
                                        "developerId",
                                        developerId
                                );
                            }

                            workspaceData.put(
                                    "createdAt",
                                    FieldValue.serverTimestamp()
                            );

                            transaction.set(
                                    workspaceRef,
                                    workspaceData
                            );
                        }

                        transaction.update(
                                reservationRef,
                                "status",
                                "approved"
                        );

                        return null;

                    }).addOnSuccessListener(unused -> {

                        Toast.makeText(
                                this,
                                "Reservation approved and workspace assigned successfully!",
                                Toast.LENGTH_LONG
                        ).show();

                        loadReservations();

                    }).addOnFailureListener(e -> Toast.makeText(
                            this,
                            "Unable to approve reservation: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show());

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to read reservation: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    // Reject and Complete continue using the existing status update.
    private void updateReservationStatus(
            String reservationId, String newStatus) {

        firestore.collection("reservations")
                .document(reservationId)
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Reservation " + newStatus + " successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                    loadReservations();

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to update reservation: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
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
    private void setupSearch() {

        etReservationSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                searchText = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void applyFilters() {

        reservationList.clear();

        for (QueryDocumentSnapshot reservation : allReservationList) {

            String boardName = reservation.getString("boardName");
            String developerId = reservation.getString("developerId");
            String status = reservation.getString("status");

            if (boardName == null) {
                boardName = "";
            }

            if (developerId == null) {
                developerId = "";
            }

            if (status == null) {
                status = "";
            }

            // Check selected reservation status.
            boolean matchesStatus =
                    selectedStatus.equals("All")
                            || status.equalsIgnoreCase(selectedStatus);

            // Get developer name and email for searching.
            String developerDetails =
                    developerSearchData.get(developerId);

            if (developerDetails == null) {
                developerDetails = "";
            }

            // Search board name, developer name, email or developer ID.
            String searchableText =
                    boardName + " "
                            + developerDetails + " "
                            + developerId;

            boolean matchesSearch = searchableText
                    .toLowerCase(Locale.ROOT)
                    .contains(searchText);

            if (matchesStatus && matchesSearch) {
                reservationList.add(reservation);
            }
        }

        adapter.notifyDataSetChanged();

        tvReservationsCount.setText(
                "Reservations (" + reservationList.size() + ")"
        );

        if (reservationList.isEmpty()) {

            tvReservationsEmpty.setVisibility(View.VISIBLE);
            rvAdminReservations.setVisibility(View.GONE);

            if (allReservationList.isEmpty()) {
                tvReservationsEmpty.setText(
                        "No reservation requests found."
                );
            } else {
                tvReservationsEmpty.setText(
                        "No reservations match your search or filter."
                );
            }

        } else {

            tvReservationsEmpty.setVisibility(View.GONE);
            rvAdminReservations.setVisibility(View.VISIBLE);
        }
    }
}
