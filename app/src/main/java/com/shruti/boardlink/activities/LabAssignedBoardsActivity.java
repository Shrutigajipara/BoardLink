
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

public class LabAssignedBoardsActivity extends AppCompatActivity {

    private LinearLayout layoutAssignedBoards;
    private TextView tvAssignedBoardsCount;
    private TextView tvAssignedBoardsEmpty;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_assigned_boards);

        layoutAssignedBoards = findViewById(R.id.layoutAssignedBoards);
        tvAssignedBoardsCount = findViewById(R.id.tvAssignedBoardsCount);
        tvAssignedBoardsEmpty = findViewById(R.id.tvAssignedBoardsEmpty);

        MaterialButton btnBack =
                findViewById(R.id.btnAssignedBoardsBack);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAssignedWorkspaces();
    }

    private void loadAssignedWorkspaces() {

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            openLoginScreen();
            return;
        }

        String labStaffId = currentUser.getUid();

        layoutAssignedBoards.removeAllViews();
        tvAssignedBoardsEmpty.setVisibility(View.GONE);
        tvAssignedBoardsCount.setText("Loading assigned workspaces...");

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

                        Toast.makeText(this,
                                "Access denied. Active Lab Staff account required.",
                                Toast.LENGTH_LONG).show();

                        openLoginScreen();
                        return;
                    }

                    firestore.collection("workspaces")
                            .whereEqualTo("labStaffId", labStaffId)
                            .get()
                            .addOnSuccessListener(querySnapshot -> {

                                int total = querySnapshot.size();

                                tvAssignedBoardsCount.setText(
                                        "Total Assigned Workspaces: " + total
                                );

                                if (total == 0) {
                                    tvAssignedBoardsEmpty.setVisibility(
                                            View.VISIBLE
                                    );
                                    return;
                                }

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

                                    if (boardId == null ||
                                            boardId.trim().isEmpty()) {

                                        addWorkspaceCard(
                                                workspaceName,
                                                "Board details unavailable",
                                                workspaceStatus,
                                                rackLocation,
                                                accessType
                                        );

                                        continue;
                                    }

                                    firestore.collection("boards")
                                            .document(boardId)
                                            .get()
                                            .addOnSuccessListener(boardDocument -> {

                                                String boardName =
                                                        boardDocument.getString("boardName");

                                                if (boardName == null ||
                                                        boardName.trim().isEmpty()) {
                                                    boardName = boardId;
                                                }

                                                addWorkspaceCard(
                                                        workspaceName,
                                                        boardName,
                                                        workspaceStatus,
                                                        rackLocation,
                                                        accessType
                                                );
                                            })
                                            .addOnFailureListener(e ->
                                                    addWorkspaceCard(
                                                            workspaceName,
                                                            boardId,
                                                            workspaceStatus,
                                                            rackLocation,
                                                            accessType
                                                    )
                                            );
                                }
                            })
                            .addOnFailureListener(e -> {

                                tvAssignedBoardsCount.setText(
                                        "Unable to load assigned workspaces"
                                );

                                Toast.makeText(this,
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to verify account: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    finish();
                });
    }

    private void addWorkspaceCard(
            String workspaceName,
            String boardName,
            String status,
            String rackLocation,
            String accessType) {

        View card = LayoutInflater.from(this).inflate(
                R.layout.item_lab_assigned_workspace,
                layoutAssignedBoards,
                false
        );

        TextView tvWorkspaceName =
                card.findViewById(R.id.tvWorkspaceName);

        TextView tvWorkspaceBoard =
                card.findViewById(R.id.tvWorkspaceBoard);

        TextView tvWorkspaceStatus =
                card.findViewById(R.id.tvWorkspaceStatus);

        TextView tvWorkspaceRack =
                card.findViewById(R.id.tvWorkspaceRack);

        TextView tvWorkspaceAccess =
                card.findViewById(R.id.tvWorkspaceAccess);

        tvWorkspaceName.setText(safe(workspaceName));
        tvWorkspaceBoard.setText("Board: " + safe(boardName));
        tvWorkspaceStatus.setText("Status: " + safe(status));
        tvWorkspaceRack.setText("Rack Location: " + safe(rackLocation));
        tvWorkspaceAccess.setText("Access Type: " + safe(accessType));

        layoutAssignedBoards.addView(card);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void openLoginScreen() {

        Intent intent = new Intent(
                LabAssignedBoardsActivity.this,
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
