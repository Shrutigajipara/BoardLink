package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DeveloperBoardsActivity extends AppCompatActivity {

    TextView tvBoardsCount, tvBoardsEmpty;
    EditText etSearchDeveloperBoards;
    RecyclerView rvDeveloperBoards;

    FirebaseFirestore firestore;

    ArrayList<QueryDocumentSnapshot> boardList;
    ArrayList<QueryDocumentSnapshot> allBoardsList;

    DeveloperBoardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_boards);

        tvBoardsCount = findViewById(R.id.tvDeveloperBoardsCount);
        tvBoardsEmpty = findViewById(R.id.tvDeveloperBoardsEmpty);
        etSearchDeveloperBoards = findViewById(R.id.etSearchDeveloperBoards);
        rvDeveloperBoards = findViewById(R.id.rvDeveloperBoards);

        firestore = FirebaseFirestore.getInstance();

        boardList = new ArrayList<>();
        allBoardsList = new ArrayList<>();

        rvDeveloperBoards.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new DeveloperBoardAdapter();
        rvDeveloperBoards.setAdapter(adapter);

        etSearchDeveloperBoards.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                filterBoards(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBoards();
    }

    private void loadBoards() {

        firestore.collection("boards")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    allBoardsList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        allBoardsList.add(document);
                    }

                    filterBoards(
                            etSearchDeveloperBoards.getText().toString()
                    );

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to load boards: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void filterBoards(String searchText) {

        boardList.clear();

        String query = searchText.trim().toLowerCase(Locale.ROOT);

        for (QueryDocumentSnapshot document : allBoardsList) {

            String boardName = getValue(document, "boardName");
            String boardFamily = getValue(document, "boardFamily");
            String manufacturer = getValue(document, "manufacturer");
            String model = getValue(document, "model");
            String protocol = getValue(document, "protocol");

            if (boardName.toLowerCase(Locale.ROOT).contains(query)
                    || boardFamily.toLowerCase(Locale.ROOT).contains(query)
                    || manufacturer.toLowerCase(Locale.ROOT).contains(query)
                    || model.toLowerCase(Locale.ROOT).contains(query)
                    || protocol.toLowerCase(Locale.ROOT).contains(query)) {

                boardList.add(document);
            }
        }

        int totalBoards = allBoardsList.size();
        int matchingBoards = boardList.size();

        if (query.isEmpty()) {

            tvBoardsCount.setText(
                    "Boards (" + totalBoards + ")"
            );

        } else {

            tvBoardsCount.setText(
                    "Boards (" + matchingBoards + "/" + totalBoards + ")"
            );
        }

        if (matchingBoards == 0) {

            tvBoardsEmpty.setVisibility(View.VISIBLE);
            rvDeveloperBoards.setVisibility(View.GONE);

            if (totalBoards == 0) {
                tvBoardsEmpty.setText(
                        "No boards are currently available."
                );
            } else {
                tvBoardsEmpty.setText(
                        "No matching boards found."
                );
            }

        } else {

            tvBoardsEmpty.setVisibility(View.GONE);
            rvDeveloperBoards.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

    private String getValue(
            QueryDocumentSnapshot document,
            String field
    ) {

        String value = document.getString(field);

        return value == null ? "" : value;
    }

    private void showReservationDialog(QueryDocumentSnapshot board) {

        String status = board.getString("status");

        if (status == null || !status.equalsIgnoreCase("available")) {

            Toast.makeText(
                    this,
                    "This board is not currently available.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        EditText etPurpose = new EditText(this);
        etPurpose.setHint("Enter reservation purpose");
        etPurpose.setMinLines(2);
        etPurpose.setPadding(30, 20, 30, 20);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Request Board Reservation")
                .setMessage("Board: " + board.getString("boardName"))
                .setView(etPurpose)
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .setPositiveButton("Submit Request", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(v -> {

            String purpose = etPurpose.getText().toString().trim();

            if (purpose.isEmpty()) {
                etPurpose.setError("Please enter the purpose");
                return;
            }

            submitReservation(board, purpose, dialog);
        }));

        dialog.show();
    }

    private void submitReservation(
            QueryDocumentSnapshot board,
            String purpose,
            AlertDialog dialog
    ) {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            Toast.makeText(
                    this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Map<String, Object> reservation = new HashMap<>();

        reservation.put("boardId", board.getId());
        reservation.put("boardName", board.getString("boardName"));
        reservation.put("developerId", user.getUid());
        reservation.put("status", "pending");
        reservation.put("purpose", purpose);
        reservation.put("requestedAt", FieldValue.serverTimestamp());

        firestore.collection("reservations")
                .add(reservation)
                .addOnSuccessListener(documentReference -> {

                    dialog.dismiss();

                    Toast.makeText(
                            this,
                            "Reservation request submitted successfully!",
                            Toast.LENGTH_LONG
                    ).show();

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Request failed: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private class DeveloperBoardAdapter
            extends RecyclerView.Adapter<DeveloperBoardAdapter.BoardViewHolder> {

        @NonNull
        @Override
        public BoardViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType
        ) {

            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_developer_board, parent, false);

            return new BoardViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                @NonNull BoardViewHolder holder,
                int position
        ) {

            QueryDocumentSnapshot board = boardList.get(position);

            String boardName = board.getString("boardName");
            String boardFamily = board.getString("boardFamily");
            String manufacturer = board.getString("manufacturer");
            String model = board.getString("model");
            String status = board.getString("status");
            String location = board.getString("location");

            holder.tvBoardName.setText(
                    "Board: " + getDisplayValue(boardName)
            );

            holder.tvBoardFamily.setText(
                    "Board Family: " + getDisplayValue(boardFamily)
            );

            holder.tvManufacturer.setText(
                    "Manufacturer: " + getDisplayValue(manufacturer)
            );

            holder.tvBoardModel.setText(
                    "Model: " + getDisplayValue(model)
            );

            holder.tvBoardStatus.setText(
                    "Status: " + getDisplayValue(status)
            );

            holder.tvBoardLocation.setText(
                    "Location: " + getDisplayValue(location)
            );

            boolean available = status != null
                    && status.equalsIgnoreCase("available");

            holder.btnRequestReservation.setEnabled(available);

            holder.btnRequestReservation.setAlpha(
                    available ? 1.0f : 0.5f
            );

            holder.btnRequestReservation.setOnClickListener(v -> {
                showReservationDialog(board);
            });
        }

        @Override
        public int getItemCount() {
            return boardList.size();
        }

        class BoardViewHolder extends RecyclerView.ViewHolder {

            TextView tvBoardName, tvBoardFamily, tvManufacturer;
            TextView tvBoardModel, tvBoardStatus, tvBoardLocation;

            MaterialButton btnRequestReservation;

            BoardViewHolder(@NonNull View itemView) {
                super(itemView);

                tvBoardName = itemView.findViewById(R.id.tvBoardName);
                tvBoardFamily = itemView.findViewById(R.id.tvBoardFamily);
                tvManufacturer = itemView.findViewById(R.id.tvManufacturer);
                tvBoardModel = itemView.findViewById(R.id.tvBoardModel);
                tvBoardStatus = itemView.findViewById(R.id.tvBoardStatus);
                tvBoardLocation = itemView.findViewById(R.id.tvBoardLocation);

                btnRequestReservation = itemView.findViewById(
                        R.id.btnRequestReservation
                );
            }
        }
    }

    private String getDisplayValue(String value) {

        return value == null || value.trim().isEmpty()
                ? "Not specified"
                : value;
    }
}