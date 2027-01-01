package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LabAssignedBoardsActivity extends AppCompatActivity {

    private LinearLayout layoutAssignedBoards;

    private TextView tvAssignedBoardsCount;
    private TextView tvAssignedBoardsEmpty;

    private EditText etSearchAssignedBoards;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private final List<WorkspaceData> assignedWorkspaces =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_assigned_boards);

        layoutAssignedBoards =
                findViewById(R.id.layoutAssignedBoards);

        tvAssignedBoardsCount =
                findViewById(R.id.tvAssignedBoardsCount);

        tvAssignedBoardsEmpty =
                findViewById(R.id.tvAssignedBoardsEmpty);

        etSearchAssignedBoards =
                findViewById(R.id.etSearchAssignedBoards);

        MaterialButton btnBack =
                findViewById(R.id.btnAssignedBoardsBack);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnBack.setOnClickListener(v -> finish());

        // Search workspace records
        etSearchAssignedBoards.addTextChangedListener(
                new TextWatcher() {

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

                        filterWorkspaces(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAssignedWorkspaces();
    }

    private void loadAssignedWorkspaces() {

        FirebaseUser currentUser =
                firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            openLoginScreen();
            return;
        }

        String labStaffId = currentUser.getUid();

        layoutAssignedBoards.removeAllViews();
        assignedWorkspaces.clear();

        tvAssignedBoardsEmpty.setVisibility(View.GONE);

        tvAssignedBoardsCount.setText(
                "Loading assigned workspaces..."
        );

        firestore.collection("users")
                .document(labStaffId)
                .get()
                .addOnSuccessListener(userDocument -> {

                    String role = userDocument.getString("role");

                    String accountStatus =
                            userDocument.getString("accountStatus");

                    if (!userDocument.exists()
                            || !"lab_staff".equals(role)
                            || !"active".equals(accountStatus)) {

                        firebaseAuth.signOut();

                        Toast.makeText(
                                this,
                                "Access denied. Active Lab Staff account required.",
                                Toast.LENGTH_LONG
                        ).show();

                        openLoginScreen();
                        return;
                    }

                    firestore.collection("workspaces")
                            .whereEqualTo("labStaffId", labStaffId)
                            .get()
                            .addOnSuccessListener(querySnapshot -> {

                                int total = querySnapshot.size();

                                if (total == 0) {

                                    tvAssignedBoardsCount.setText(
                                            "Total Assigned Workspaces: 0"
                                    );

                                    tvAssignedBoardsEmpty.setText(
                                            "No assigned workspaces available."
                                    );

                                    tvAssignedBoardsEmpty.setVisibility(
                                            View.VISIBLE
                                    );

                                    return;
                                }

                                final int[] remaining = {total};

                                for (DocumentSnapshot document :
                                        querySnapshot.getDocuments()) {

                                    String workspaceName =
                                            document.getString("workspaceName");

                                    String boardId =
                                            document.getString("boardId");

                                    String workspaceStatus =
                                            document.getString("status");

                                    String rackLocation =
                                            document.getString("rackLocation");

                                    String accessType =
                                            document.getString("accessType");

                                    if (boardId == null
                                            || boardId.trim().isEmpty()) {

                                        addWorkspaceToList(
                                                new WorkspaceData(
                                                        workspaceName,
                                                        "Board details unavailable",
                                                        "Not available",
                                                        "Not available",
                                                        "Not available",
                                                        workspaceStatus,
                                                        rackLocation,
                                                        accessType
                                                )
                                        );

                                        remaining[0]--;
                                        finishLoadingIfComplete(remaining[0]);
                                        continue;
                                    }

                                    firestore.collection("boards")
                                            .document(boardId)
                                            .get()
                                            .addOnSuccessListener(boardDocument -> {

                                                String boardName =
                                                        boardDocument.getString("boardName");

                                                String manufacturer =
                                                        boardDocument.getString("manufacturer");

                                                String model =
                                                        boardDocument.getString("model");

                                                String protocol =
                                                        boardDocument.getString("protocol");

                                                if (boardName == null
                                                        || boardName.trim().isEmpty()) {
                                                    boardName = boardId;
                                                }

                                                addWorkspaceToList(
                                                        new WorkspaceData(
                                                                workspaceName,
                                                                boardName,
                                                                manufacturer,
                                                                model,
                                                                protocol,
                                                                workspaceStatus,
                                                                rackLocation,
                                                                accessType
                                                        )
                                                );

                                                remaining[0]--;
                                                finishLoadingIfComplete(
                                                        remaining[0]
                                                );
                                            })
                                            .addOnFailureListener(e -> {

                                                addWorkspaceToList(
                                                        new WorkspaceData(
                                                                workspaceName,
                                                                boardId,
                                                                "Not available",
                                                                "Not available",
                                                                "Not available",
                                                                workspaceStatus,
                                                                rackLocation,
                                                                accessType
                                                        )
                                                );

                                                remaining[0]--;
                                                finishLoadingIfComplete(
                                                        remaining[0]
                                                );
                                            });
                                }
                            })
                            .addOnFailureListener(e -> {

                                tvAssignedBoardsCount.setText(
                                        "Unable to load assigned workspaces"
                                );

                                tvAssignedBoardsEmpty.setText(
                                        "Unable to load workspaces. Please try again."
                                );

                                tvAssignedBoardsEmpty.setVisibility(
                                        View.VISIBLE
                                );

                                Toast.makeText(
                                        this,
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Unable to verify account: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                });
    }

    private void addWorkspaceToList(WorkspaceData workspace) {

        assignedWorkspaces.add(workspace);
    }

    private void finishLoadingIfComplete(int remaining) {

        if (remaining == 0) {

            filterWorkspaces(
                    etSearchAssignedBoards.getText().toString()
            );
        }
    }

    // Search and filter workspace records
    private void filterWorkspaces(String searchText) {

        String query = searchText
                .trim()
                .toLowerCase(Locale.ROOT);

        layoutAssignedBoards.removeAllViews();

        int filteredCount = 0;

        for (WorkspaceData workspace : assignedWorkspaces) {

            boolean matches =
                    safe(workspace.workspaceName)
                            .toLowerCase(Locale.ROOT)
                            .contains(query)

                            || safe(workspace.boardName)
                            .toLowerCase(Locale.ROOT)
                            .contains(query)

                            || safe(workspace.manufacturer)
                            .toLowerCase(Locale.ROOT)
                            .contains(query);

            if (matches) {

                addWorkspaceCard(workspace);
                filteredCount++;
            }
        }

        if (query.isEmpty()) {

            tvAssignedBoardsCount.setText(
                    "Total Assigned Workspaces: "
                            + assignedWorkspaces.size()
            );

        } else {

            tvAssignedBoardsCount.setText(
                    "Showing " + filteredCount
                            + " of " + assignedWorkspaces.size()
                            + " assigned workspaces"
            );
        }

        if (filteredCount == 0) {

            if (assignedWorkspaces.isEmpty()) {

                tvAssignedBoardsEmpty.setText(
                        "No assigned workspaces available."
                );

            } else {

                tvAssignedBoardsEmpty.setText(
                        "No matching workspaces found."
                );
            }

            tvAssignedBoardsEmpty.setVisibility(View.VISIBLE);

        } else {

            tvAssignedBoardsEmpty.setVisibility(View.GONE);
        }
    }

    // Display one workspace card using XML
    private void addWorkspaceCard(WorkspaceData workspace) {

        View card = LayoutInflater.from(this).inflate(
                R.layout.item_lab_assigned_workspace,
                layoutAssignedBoards,
                false
        );

        TextView tvWorkspaceName =
                card.findViewById(R.id.tvWorkspaceName);

        TextView tvWorkspaceBoard =
                card.findViewById(R.id.tvWorkspaceBoard);

        TextView tvWorkspaceManufacturer =
                card.findViewById(R.id.tvWorkspaceManufacturer);

        TextView tvWorkspaceModel =
                card.findViewById(R.id.tvWorkspaceModel);

        TextView tvWorkspaceProtocol =
                card.findViewById(R.id.tvWorkspaceProtocol);

        TextView tvWorkspaceStatus =
                card.findViewById(R.id.tvWorkspaceStatus);

        TextView tvWorkspaceRack =
                card.findViewById(R.id.tvWorkspaceRack);

        TextView tvWorkspaceAccess =
                card.findViewById(R.id.tvWorkspaceAccess);

        tvWorkspaceName.setText(safe(workspace.workspaceName));

        tvWorkspaceBoard.setText(
                "Board: " + safe(workspace.boardName)
        );

        tvWorkspaceManufacturer.setText(
                "Manufacturer: " + safe(workspace.manufacturer)
        );

        tvWorkspaceModel.setText(
                "Model: " + safe(workspace.model)
        );

        tvWorkspaceProtocol.setText(
                "Protocol: " + safe(workspace.protocol)
        );

        tvWorkspaceStatus.setText(
                "Status: " + safe(workspace.status)
        );

        tvWorkspaceRack.setText(
                "Rack Location: " + safe(workspace.rackLocation)
        );

        tvWorkspaceAccess.setText(
                "Access Type: " + safe(workspace.accessType)
        );

        layoutAssignedBoards.addView(card);
    }

    private String safe(String value) {

        return value == null || value.trim().isEmpty()
                ? "Not available"
                : value;
    }

    // Workspace data model
    private static class WorkspaceData {

        String workspaceName;
        String boardName;
        String manufacturer;
        String model;
        String protocol;
        String status;
        String rackLocation;
        String accessType;

        WorkspaceData(
                String workspaceName,
                String boardName,
                String manufacturer,
                String model,
                String protocol,
                String status,
                String rackLocation,
                String accessType) {

            this.workspaceName = workspaceName;
            this.boardName = boardName;
            this.manufacturer = manufacturer;
            this.model = model;
            this.protocol = protocol;
            this.status = status;
            this.rackLocation = rackLocation;
            this.accessType = accessType;
        }
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                LabAssignedBoardsActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();

    }
}