
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.HashMap;
import java.util.Map;

public class AddBoardActivity extends AppCompatActivity {

    EditText etBoardName, etBoardFamily, etManufacturer;
    EditText etBoardModel, etBoardDescription, etConnectivity;
    EditText etBoardStatus, etRackLocation;

    MaterialButton btnSaveBoard, btnCancelBoard;

    FirebaseFirestore firestore;

    String boardId;
    boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_board);

        firestore = FirebaseFirestore.getInstance();

        etBoardName = findViewById(R.id.etBoardName);
        etBoardFamily = findViewById(R.id.etBoardFamily);
        etManufacturer = findViewById(R.id.etManufacturer);
        etBoardModel = findViewById(R.id.etBoardModel);
        etBoardDescription = findViewById(R.id.etBoardDescription);
        etConnectivity = findViewById(R.id.etConnectivity);
        etBoardStatus = findViewById(R.id.etBoardStatus);
        etRackLocation = findViewById(R.id.etRackLocation);

        btnSaveBoard = findViewById(R.id.btnSaveBoard);
        btnCancelBoard = findViewById(R.id.btnCancelBoard);

        boardId = getIntent().getStringExtra("boardId");

        if (boardId != null) {
            isEditMode = true;
            btnSaveBoard.setText("Update Board");
            loadBoardDetails();
        }

        btnSaveBoard.setOnClickListener(v -> saveBoard());

        btnCancelBoard.setOnClickListener(v -> finish());
    }

    private void loadBoardDetails() {

        firestore.collection("boards")
                .document(boardId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        Toast.makeText(this,
                                "Board not found",
                                Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    etBoardName.setText(document.getString("boardName"));
                    etBoardFamily.setText(document.getString("boardFamily"));
                    etManufacturer.setText(document.getString("manufacturer"));
                    etBoardModel.setText(document.getString("model"));
                    etBoardDescription.setText(document.getString("description"));
                    etConnectivity.setText(document.getString("connectivity"));
                    etBoardStatus.setText(document.getString("status"));
                    etRackLocation.setText(document.getString("location"));

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to load board: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                });
    }

    private void saveBoard() {

        String boardName = etBoardName.getText().toString().trim();
        String boardFamily = etBoardFamily.getText().toString().trim();
        String manufacturer = etManufacturer.getText().toString().trim();
        String model = etBoardModel.getText().toString().trim();
        String description = etBoardDescription.getText().toString().trim();
        String connectivity = etConnectivity.getText().toString().trim();
        String status = etBoardStatus.getText().toString().trim().toLowerCase();
        String location = etRackLocation.getText().toString().trim();

        if (boardName.isEmpty() || boardFamily.isEmpty()
                || manufacturer.isEmpty() || model.isEmpty()
                || description.isEmpty() || connectivity.isEmpty()
                || status.isEmpty() || location.isEmpty()) {

            Toast.makeText(this,
                    "Please fill all board details",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!status.equals("available")
                && !status.equals("reserved")
                && !status.equals("maintenance")) {

            etBoardStatus.setError(
                    "Enter available, reserved or maintenance"
            );
            return;
        }

        Map<String, Object> board = new HashMap<>();

        board.put("boardName", boardName);
        board.put("boardFamily", boardFamily);
        board.put("manufacturer", manufacturer);
        board.put("model", model);
        board.put("description", description);
        board.put("connectivity", connectivity);
        board.put("status", status);
        board.put("location", location);

        btnSaveBoard.setEnabled(false);

        if (isEditMode) {

            firestore.collection("boards")
                    .document(boardId)
                    .update(board)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(this,
                                "Board updated successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .addOnFailureListener(e -> {

                        btnSaveBoard.setEnabled(true);

                        Toast.makeText(this,
                                "Unable to update board: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });

        } else {

            firestore.collection("boards")
                    .add(board)
                    .addOnSuccessListener(documentReference -> {

                        Toast.makeText(this,
                                "Board added successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .addOnFailureListener(e -> {

                        btnSaveBoard.setEnabled(true);

                        Toast.makeText(this,
                                "Unable to add board: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        }
    }
}
