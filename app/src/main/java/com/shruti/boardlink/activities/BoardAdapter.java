
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.List;

public class BoardAdapter extends RecyclerView.Adapter<BoardAdapter.BoardViewHolder> {

    private final List<QueryDocumentSnapshot> boardList;
    private final OnBoardDeletedListener deleteListener;

    public interface OnBoardDeletedListener {
        void onBoardDeleted();
    }

    public BoardAdapter(
            List<QueryDocumentSnapshot> boardList,
            OnBoardDeletedListener deleteListener) {

        this.boardList = boardList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public BoardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_board, parent, false);

        return new BoardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BoardViewHolder holder, int position) {

        QueryDocumentSnapshot board = boardList.get(position);

        holder.tvBoardName.setText("Board: " + board.getString("boardName"));
        holder.tvBoardFamily.setText("Board Family: " + board.getString("boardFamily"));
        holder.tvManufacturer.setText("Manufacturer: " + board.getString("manufacturer"));
        holder.tvBoardModel.setText("Model: " + board.getString("model"));

        String protocol = board.getString("protocol");

        if (protocol == null || protocol.trim().isEmpty()) {
            holder.tvBoardProtocol.setText("Protocol: Not specified");
        } else {
            holder.tvBoardProtocol.setText("Protocol: " + protocol);
        }

        holder.tvBoardStatus.setText("Status: " + board.getString("status"));
        holder.tvBoardLocation.setText("Location: " + board.getString("location"));

        holder.btnEditBoard.setOnClickListener(v -> {

            Intent intent = new Intent(v.getContext(), AddBoardActivity.class);
            intent.putExtra("boardId", board.getId());
            v.getContext().startActivity(intent);

        });

        holder.btnDeleteBoard.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Board")
                    .setMessage("Are you sure you want to delete "
                            + board.getString("boardName") + "?")
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Delete", (dialog, which) -> {

                        FirebaseFirestore.getInstance()
                                .collection("boards")
                                .document(board.getId())
                                .delete()
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            v.getContext(),
                                            "Board deleted successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    deleteListener.onBoardDeleted();

                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(
                                            v.getContext(),
                                            "Unable to delete board: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();

                                });

                    })
                    .show();

        });
    }

    @Override
    public int getItemCount() {
        return boardList.size();
    }

    static class BoardViewHolder extends RecyclerView.ViewHolder {

        TextView tvBoardName, tvBoardFamily, tvManufacturer;
        TextView tvBoardModel, tvBoardProtocol;
        TextView tvBoardStatus, tvBoardLocation;

        MaterialButton btnEditBoard, btnDeleteBoard;

        public BoardViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBoardName = itemView.findViewById(R.id.tvBoardName);
            tvBoardFamily = itemView.findViewById(R.id.tvBoardFamily);
            tvManufacturer = itemView.findViewById(R.id.tvManufacturer);
            tvBoardModel = itemView.findViewById(R.id.tvBoardModel);
            tvBoardProtocol = itemView.findViewById(R.id.tvBoardProtocol);
            tvBoardStatus = itemView.findViewById(R.id.tvBoardStatus);
            tvBoardLocation = itemView.findViewById(R.id.tvBoardLocation);

            btnEditBoard = itemView.findViewById(R.id.btnEditBoard);
            btnDeleteBoard = itemView.findViewById(R.id.btnDeleteBoard);
        }
    }
}
