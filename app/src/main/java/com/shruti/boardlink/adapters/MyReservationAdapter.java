package com.shruti.boardlink.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MyReservationAdapter extends RecyclerView.Adapter<MyReservationAdapter.ReservationViewHolder> {

    private final ArrayList<QueryDocumentSnapshot> reservationList;

    public MyReservationAdapter(ArrayList<QueryDocumentSnapshot> reservationList) {
        this.reservationList = reservationList;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_reservation, parent, false);

        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReservationViewHolder holder, int position) {

        QueryDocumentSnapshot reservation = reservationList.get(position);

        String boardName = reservation.getString("boardName");
        String purpose = reservation.getString("purpose");
        String status = reservation.getString("status");

        holder.tvBoardName.setText(
                "Board: " + (boardName == null ? "Unknown" : boardName)
        );

        holder.tvPurpose.setText(
                "Purpose: " + (purpose == null ? "Not specified" : purpose)
        );

        holder.tvStatus.setText(
                "Status: " + (status == null ? "Unknown" : status)
        );

        Timestamp timestamp = reservation.getTimestamp("requestedAt");

        if (timestamp != null) {
            Date date = timestamp.toDate();

            SimpleDateFormat formatter = new SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a",
                    Locale.getDefault()
            );

            holder.tvDate.setText(
                    "Requested: " + formatter.format(date)
            );
        } else {
            holder.tvDate.setText("Requested: Date unavailable");
        }
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {

        TextView tvBoardName, tvPurpose, tvStatus, tvDate;

        ReservationViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBoardName = itemView.findViewById(R.id.tvMyReservationBoard);
            tvPurpose = itemView.findViewById(R.id.tvMyReservationPurpose);
            tvStatus = itemView.findViewById(R.id.tvMyReservationStatus);
            tvDate = itemView.findViewById(R.id.tvMyReservationDate);
        }
    }
}