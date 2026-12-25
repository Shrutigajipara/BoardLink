
package com.shruti.boardlink.activities;

import android.os.Bundle;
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
import java.util.Map;

public class DeveloperBoardsActivity extends AppCompatActivity {

    TextView tvBoardsCount, tvBoardsEmpty;
    RecyclerView rvDeveloperBoards;

    FirebaseFirestore firestore;
    ArrayList<QueryDocumentSnapshot> boardList;
    DeveloperBoardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_boards);

        tvBoardsCount = findViewById(R.id.tvDeveloperBoardsCount);
        tvBoardsEmpty = findViewById(R.id.tvDeveloperBoardsEmpty);
        rvDeveloperBoards = findViewById(R.id.rvDeveloperBoards);

        firestore = FirebaseFirestore.getInstance();
        boardList = new ArrayList<>();

        rvDeveloperBoards.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new DeveloperBoardAdapter();
        rvDeveloperBoards.setAdapter(adapter);

        loadBoards();
    }

    private void loadBoards() {

        firestore.collection("boards")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    boardList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        boardList.add(document);
                    }

                    tvBoardsCount.setText(
                            "Boards (" + boardList.size() + ")"
                    );

                    if (boardList.isEmpty()) {
                        tvBoardsEmpty.setVisibility(View.VISIBLE);
                        rvDeveloperBoards.setVisibility(View.GONE);
                    } else {
                        tvBoardsEmpty.setVisibility(View.GONE);
                        rvDeveloperBoards.setVisibility(View.VISIBLE);
                    }

                    adapter.notifyDataSetChanged();

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to load boards: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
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

        new AlertDialog.Builder(this)
                .setTitle("Request Board Reservation")
                .setMessage("Board: " + board.getString("boardName"))
                .setView(etPurpose)
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Submit Request", null)
                .create();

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
            AlertDialog dialog) {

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
                @NonNull ViewGroup parent, int viewType) {

            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_developer_board, parent, false);

            return new BoardViewHolder(view);
        }

        @Override
        public void onBindViewHolder(
                @NonNull BoardViewHolder holder, int position) {

            QueryDocumentSnapshot board = boardList.get(position);

            holder.tvBoardName.setText(
                    "Board: " + board.getString("boardName")
            );

            holder.tvBoardFamily.setText(
                    "Board Family: " + board.getString("boardFamily")
            );

            holder.tvManufacturer.setText(
                    "Manufacturer: " + board.getString("manufacturer")
            );

            holder.tvBoardModel.setText(
                    "Model: " + board.getString("model")
            );

            String status = board.getString("status");

            holder.tvBoardStatus.setText(
                    "Status: " + (status == null ? "Unknown" : status)
            );

            holder.tvBoardLocation.setText(
                    "Location: " + board.getString("location")
            );

            boolean available = status != null
                    && status.equalsIgnoreCase("available");

            holder.btnRequestReservation.setEnabled(available);

            holder.btnRequestReservation.setAlpha(
                    available ? 1.0f : 0.5f
            );

            holder.btnRequestReservation.setOnClickListener(v ->
                    showReservationDialog(board)
            );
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
}
