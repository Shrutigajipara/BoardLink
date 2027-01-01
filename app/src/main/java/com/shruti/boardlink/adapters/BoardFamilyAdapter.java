
package com.shruti.boardlink.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.List;

public class BoardFamilyAdapter extends RecyclerView.Adapter<BoardFamilyAdapter.FamilyViewHolder> {

    private final List<QueryDocumentSnapshot> familyList;
    private final OnFamilyActionListener listener;

    public interface OnFamilyActionListener {
        void onFamilyUpdated();
    }

    public BoardFamilyAdapter(List<QueryDocumentSnapshot> familyList,
                              OnFamilyActionListener listener) {
        this.familyList = familyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FamilyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_board_family, parent, false);

        return new FamilyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FamilyViewHolder holder, int position) {

        QueryDocumentSnapshot family = familyList.get(position);

        String familyId = family.getId();

        holder.tvFamilyName.setText(family.getString("familyName"));
        holder.tvFamilyManufacturer.setText(
                "Manufacturer: " + family.getString("manufacturer"));
        holder.tvFamilyDescription.setText(family.getString("description"));

        holder.btnEditFamily.setOnClickListener(v -> {

            View dialogView = LayoutInflater.from(v.getContext())
                    .inflate(R.layout.dialog_edit_board_family, null);

            TextView etName = dialogView.findViewById(R.id.etEditFamilyName);
            TextView etManufacturer = dialogView.findViewById(R.id.etEditFamilyManufacturer);
            TextView etDescription = dialogView.findViewById(R.id.etEditFamilyDescription);

            etName.setText(family.getString("familyName"));
            etManufacturer.setText(family.getString("manufacturer"));
            etDescription.setText(family.getString("description"));

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Edit Board Family")
                    .setView(dialogView)
                    .setPositiveButton("Update", (dialog, which) -> {

                        String name = etName.getText().toString().trim();
                        String manufacturer = etManufacturer.getText().toString().trim();
                        String description = etDescription.getText().toString().trim();

                        if (name.isEmpty() || manufacturer.isEmpty() || description.isEmpty()) {
                            Toast.makeText(v.getContext(),
                                    "All fields are required",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        FirebaseFirestore.getInstance()
                                .collection("boardFamilies")
                                .document(familyId)
                                .update(
                                        "familyName", name,
                                        "manufacturer", manufacturer,
                                        "description", description
                                )
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(v.getContext(),
                                            "Board family updated successfully!",
                                            Toast.LENGTH_SHORT).show();
                                    listener.onFamilyUpdated();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(v.getContext(),
                                                "Update failed: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show()
                                );
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.btnDeleteFamily.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Board Family")
                    .setMessage("Are you sure you want to delete "
                            + family.getString("familyName") + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {

                        FirebaseFirestore.getInstance()
                                .collection("boardFamilies")
                                .document(familyId)
                                .delete()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(v.getContext(),
                                            "Board family deleted successfully!",
                                            Toast.LENGTH_SHORT).show();
                                    listener.onFamilyUpdated();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(v.getContext(),
                                                "Delete failed: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show()
                                );
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return familyList.size();
    }

    static class FamilyViewHolder extends RecyclerView.ViewHolder {

        TextView tvFamilyName;
        TextView tvFamilyManufacturer;
        TextView tvFamilyDescription;

        MaterialButton btnEditFamily, btnDeleteFamily;

        public FamilyViewHolder(@NonNull View itemView) {
            super(itemView);

            tvFamilyName = itemView.findViewById(R.id.tvFamilyName);
            tvFamilyManufacturer = itemView.findViewById(R.id.tvFamilyManufacturer);
            tvFamilyDescription = itemView.findViewById(R.id.tvFamilyDescription);

            btnEditFamily = itemView.findViewById(R.id.btnEditFamily);
            btnDeleteFamily = itemView.findViewById(R.id.btnDeleteFamily);
        }
    }
}
