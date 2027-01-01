
package com.shruti.boardlink.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.ArrayList;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    public interface ReservationActionListener {
        void onReservationAction(String reservationId, String newStatus);
    }

    private final ArrayList<QueryDocumentSnapshot> reservationList;
    private final FirebaseFirestore firestore;
    private final ReservationActionListener listener;

    public ReservationAdapter(
            ArrayList<QueryDocumentSnapshot> reservationList,
            FirebaseFirestore firestore,
            ReservationActionListener listener) {

        this.reservationList = reservationList;
        this.firestore = firestore;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation, parent, false);

        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReservationViewHolder holder, int position) {

        QueryDocumentSnapshot reservation = reservationList.get(position);

        String reservationId = reservation.getId();
        String boardName = reservation.getString("boardName");
        String developerId = reservation.getString("developerId");
        String purpose = reservation.getString("purpose");
        String status = reservation.getString("status");

        holder.tvBoard.setText(
                "Board: " + (boardName == null ? "Unknown" : boardName));

        holder.tvPurpose.setText(
                "Purpose: " + (purpose == null ? "Not specified" : purpose));

        holder.tvStatus.setText(
                "Status: " + (status == null ? "Unknown" : status));

        holder.tvDeveloper.setText("Developer: Loading...");
        holder.tvEmail.setText("Email: Loading...");

        if (developerId != null) {
            holder.tvDeveloper.setTag(developerId);

            firestore.collection("users")
                    .document(developerId)
                    .get()
                    .addOnSuccessListener(userDocument -> {

                        if (!developerId.equals(holder.tvDeveloper.getTag())) {
                            return;
                        }

                        if (userDocument.exists()) {
                            String name = userDocument.getString("fullName");
                            String email = userDocument.getString("email");

                            holder.tvDeveloper.setText(
                                    "Developer: " +
                                            (name == null ? "Unknown" : name));

                            holder.tvEmail.setText(
                                    "Email: " +
                                            (email == null ? "Unknown" : email));

                        } else {
                            holder.tvDeveloper.setText("Developer: Unknown");
                            holder.tvEmail.setText("Email: Unknown");
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (developerId.equals(holder.tvDeveloper.getTag())) {
                            holder.tvDeveloper.setText("Developer: Unavailable");
                            holder.tvEmail.setText("Email: Unavailable");
                        }
                    });

        } else {
            holder.tvDeveloper.setText("Developer: Unknown");
            holder.tvEmail.setText("Email: Unknown");
        }

        boolean pending = status != null
                && status.equalsIgnoreCase("pending");

        boolean approved = status != null
                && status.equalsIgnoreCase("approved");

        holder.btnApprove.setVisibility(pending ? View.VISIBLE : View.GONE);
        holder.btnReject.setVisibility(pending ? View.VISIBLE : View.GONE);
        holder.btnComplete.setVisibility(approved ? View.VISIBLE : View.GONE);

        holder.btnApprove.setOnClickListener(v ->
                listener.onReservationAction(reservationId, "approved"));

        holder.btnReject.setOnClickListener(v ->
                listener.onReservationAction(reservationId, "rejected"));

        holder.btnComplete.setOnClickListener(v ->
                listener.onReservationAction(reservationId, "completed"));
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {

        TextView tvBoard, tvDeveloper, tvEmail, tvPurpose, tvStatus;
        MaterialButton btnApprove, btnReject, btnComplete;

        ReservationViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBoard = itemView.findViewById(R.id.tvReservationBoard);
            tvDeveloper = itemView.findViewById(R.id.tvReservationDeveloper);
            tvEmail = itemView.findViewById(R.id.tvReservationEmail);
            tvPurpose = itemView.findViewById(R.id.tvReservationPurpose);
            tvStatus = itemView.findViewById(R.id.tvReservationStatus);

            btnApprove = itemView.findViewById(R.id.btnReservationApprove);
            btnReject = itemView.findViewById(R.id.btnReservationReject);
            btnComplete = itemView.findViewById(R.id.btnReservationComplete);
        }
    }
}
