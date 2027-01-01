
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;
import java.util.Arrays;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import com.shruti.boardlink.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AddBoardActivity extends AppCompatActivity {

    EditText etBoardName, etManufacturer;
    EditText etBoardModel, etBoardDescription, etConnectivity, etProtocol;
    EditText etRackLocation;
    AutoCompleteTextView etBoardStatus;

    AutoCompleteTextView etBoardFamily;

    MaterialButton btnSaveBoard, btnCancelBoard;

    FirebaseFirestore firestore;

    String boardId;
    String existingBoardFamily;

    boolean isEditMode = false;
    boolean familyListLoaded = false;

    ArrayList<String> familyNames = new ArrayList<>();
    Map<String, String> familyManufacturers = new HashMap<>();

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
        etProtocol = findViewById(R.id.etProtocol);
        etBoardStatus = findViewById(R.id.etBoardStatus);

        String[] boardStatuses = {
                "available",
                "reserved",
                "maintenance"
        };

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_board_dropdown,
                R.id.tvDropdownItem,
                Arrays.asList(getResources().getStringArray(R.array.board_statuses))
        );

        etBoardStatus.setAdapter(statusAdapter);


        etBoardStatus.setAdapter(statusAdapter);

        etBoardStatus.setOnClickListener(v -> {
            etBoardStatus.requestFocus();
            etBoardStatus.showDropDown();
        });

        etBoardStatus.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                etBoardStatus.showDropDown();
            }
        });

        etRackLocation = findViewById(R.id.etRackLocation);

        btnSaveBoard = findViewById(R.id.btnSaveBoard);
        btnCancelBoard = findViewById(R.id.btnCancelBoard);

        boardId = getIntent().getStringExtra("boardId");

        if (boardId != null) {
            isEditMode = true;
            btnSaveBoard.setText("Update Board");
            setTitle("Edit Board");
            loadBoardDetails();
        }

        loadBoardFamilies();
        etBoardFamily.setOnClickListener(v -> {
            etBoardFamily.requestFocus();
            etBoardFamily.showDropDown();
        });

        etBoardFamily.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                etBoardFamily.showDropDown();
            }
        });

        etBoardFamily.setOnItemClickListener((parent, view, position, id) -> {

            String selectedFamily = familyNames.get(position);

            String manufacturer =
                    familyManufacturers.get(selectedFamily);

            if (manufacturer != null) {
                etManufacturer.setText(manufacturer);
            }
        });

        btnSaveBoard.setOnClickListener(v -> saveBoard());

        btnCancelBoard.setOnClickListener(v -> finish());
    }

    private void loadBoardFamilies() {

        firestore.collection("boardFamilies")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    familyNames.clear();
                    familyManufacturers.clear();

                    for (DocumentSnapshot document : querySnapshot) {

                        String familyName = document.getString("familyName");
                        String manufacturer = document.getString("manufacturer");

                        if (familyName != null && !familyName.trim().isEmpty()) {

                            familyNames.add(familyName);
                            familyManufacturers.put(
                                    familyName,
                                    manufacturer == null ? "" : manufacturer
                            );
                        }
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            R.layout.item_board_dropdown,
                            R.id.tvDropdownItem,
                            familyNames
                    );

                    etBoardFamily.setAdapter(adapter);
                    familyListLoaded = true;

                    if (existingBoardFamily != null) {
                        etBoardFamily.setText(existingBoardFamily, false);
                    }

                    if (familyNames.isEmpty()) {
                        Toast.makeText(this,
                                "No board families available. Add a family first.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to load board families: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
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

                    existingBoardFamily = document.getString("boardFamily");

                    if (familyListLoaded && existingBoardFamily != null) {
                        etBoardFamily.setText(existingBoardFamily, false);
                    }

                    etManufacturer.setText(document.getString("manufacturer"));
                    etBoardModel.setText(document.getString("model"));
                    etBoardDescription.setText(document.getString("description"));
                    etConnectivity.setText(document.getString("connectivity"));
                    etProtocol.setText(document.getString("protocol"));
                    etBoardStatus.setText(document.getString("status"),false);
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
        String protocol = etProtocol.getText().toString().trim();
        String status = etBoardStatus.getText().toString().trim().toLowerCase();
        String location = etRackLocation.getText().toString().trim();

        if (boardName.isEmpty()) {
            etBoardName.setError("Enter board name");
            etBoardName.requestFocus();
            return;
        }

        if (boardFamily.isEmpty()) {
            etBoardFamily.setError("Select board family");
            etBoardFamily.requestFocus();
            return;
        }

        if (!familyManufacturers.containsKey(boardFamily)) {
            etBoardFamily.setError("Select a family from the dropdown");
            etBoardFamily.requestFocus();
            return;
        }

        manufacturer = familyManufacturers.get(boardFamily);

        if (manufacturer == null || manufacturer.trim().isEmpty()) {
            etManufacturer.setError("Manufacturer is missing for this family");
            return;
        }

        etManufacturer.setText(manufacturer);

        if (model.isEmpty() || description.isEmpty()
                || connectivity.isEmpty() || protocol.isEmpty()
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
        board.put("protocol", protocol);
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
