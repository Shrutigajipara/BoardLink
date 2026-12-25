
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.ArrayList;

public class ManageReservationsActivity extends AppCompatActivity {

    TextView tvReservationsCount, tvReservationsEmpty;
    RecyclerView rvAdminReservations;

    FirebaseFirestore firestore;
    ArrayList<QueryDocumentSnapshot> reservationList;
    ReservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_reservations);

        tvReservationsCount = findViewById(R.id.tvAdminReservationsCount);
        tvReservationsEmpty = findViewById(R.id.tvAdminReservationsEmpty);
        rvAdminReservations = findViewById(R.id.rvAdminReservations);

        firestore = FirebaseFirestore.getInstance();
        reservationList = new ArrayList<>();

        rvAdminReservations.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new ReservationAdapter();
        rvAdminReservations.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }

    private void loadReservations() {

        firestore.collection("reservations")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    reservationList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        reservationList.add(document);
                    }

                    tvReservationsCount.setText(
                            "Reservations (" + reservationList.size() + ")"
                    );

                    if (reservationList.isEmpty()) {
                        tvReservationsEmpty.setVisibility(View.VISIBLE);
                        rvAdminReservations.setVisibility(View.GONE);
                    } else {
                        tvReservationsEmpty.setVisibility(View.GONE);
                        rvAdminReservations.setVisibility(View.VISIBLE);
                    }

                    adapter.notifyDataSetChanged();

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to load reservations: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private void updateReservationStatus(
            String reservationId, String newStatus) {

        firestore.collection("reservations")
                .document(reservationId)
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Reservation " + newStatus + " successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                    loadReservations();
                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to update reservation: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        );
    }

    private TextView createText(String value, int size, boolean bold) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(Color.parseColor("#202832"));
        text.setTextSize(size);
        text.setTypeface(
                android.graphics.Typeface.create(
                        "serif", bold
                                ? android.graphics.Typeface.BOLD
                                : android.graphics.Typeface.NORMAL
                )
        );

        // Apply BoardLink font.
        text.setTypeface(
                androidx.core.content.res.ResourcesCompat.getFont(
                        this, R.font.zen_antique
                ),
                bold ? android.graphics.Typeface.BOLD
                        : android.graphics.Typeface.NORMAL
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(7);
        text.setLayoutParams(params);

        return text;
    }

    private class ReservationAdapter
            extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

        @NonNull
        @Override
        public ReservationViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {

            MaterialCardView card = new MaterialCardView(
                    ManageReservationsActivity.this
            );

            RecyclerView.LayoutParams cardParams =
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(dp(8), dp(8), dp(8), dp(8));

            card.setLayoutParams(cardParams);
            card.setRadius(dp(14));
            card.setCardElevation(dp(3));
            card.setStrokeWidth(dp(1));
            card.setStrokeColor(Color.parseColor("#B28B50"));
            card.setCardBackgroundColor(Color.WHITE);

            LinearLayout content = new LinearLayout(
                    ManageReservationsActivity.this
            );

            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(16), dp(16), dp(16), dp(16));

            card.addView(content);

            TextView tvBoard = createText("", 18, true);
            TextView tvDeveloper = createText("", 14, false);
            TextView tvEmail = createText("", 14, false);
            TextView tvPurpose = createText("", 14, false);
            TextView tvStatus = createText("", 15, true);

            LinearLayout buttons = new LinearLayout(
                    ManageReservationsActivity.this
            );

            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setGravity(Gravity.CENTER_VERTICAL);

            MaterialButton btnApprove = createButton("Approve");
            MaterialButton btnReject = createButton("Reject");
            MaterialButton btnComplete = createButton("Complete");

            buttons.addView(btnApprove);
            buttons.addView(btnReject);
            buttons.addView(btnComplete);

            content.addView(tvBoard);
            content.addView(tvDeveloper);
            content.addView(tvEmail);
            content.addView(tvPurpose);
            content.addView(tvStatus);
            content.addView(buttons);

            return new ReservationViewHolder(
                    card, tvBoard, tvDeveloper, tvEmail,
                    tvPurpose, tvStatus,
                    btnApprove, btnReject, btnComplete
            );
        }

        @Override
        public void onBindViewHolder(
                @NonNull ReservationViewHolder holder, int position) {

            QueryDocumentSnapshot reservation =
                    reservationList.get(position);

            String reservationId = reservation.getId();
            String boardName = reservation.getString("boardName");
            String developerId = reservation.getString("developerId");
            String purpose = reservation.getString("purpose");
            String status = reservation.getString("status");

            holder.tvBoard.setText(
                    "Board: " + (boardName == null ? "Unknown" : boardName)
            );

            holder.tvPurpose.setText(
                    "Purpose: " + (purpose == null ? "Not specified" : purpose)
            );

            holder.tvStatus.setText(
                    "Status: " + (status == null ? "Unknown" : status)
            );

            holder.tvDeveloper.setText("Developer: Loading...");
            holder.tvEmail.setText("Email: Loading...");

            if (developerId != null) {

                firestore.collection("users")
                        .document(developerId)
                        .get()
                        .addOnSuccessListener(userDocument -> {

                            if (userDocument.exists()) {

                                String name = userDocument.getString("fullName");
                                String email = userDocument.getString("email");

                                holder.tvDeveloper.setText(
                                        "Developer: " +
                                                (name == null ? "Unknown" : name)
                                );

                                holder.tvEmail.setText(
                                        "Email: " +
                                                (email == null ? "Unknown" : email)
                                );

                            } else {
                                holder.tvDeveloper.setText("Developer: Unknown");
                                holder.tvEmail.setText("Email: Unknown");
                            }
                        })
                        .addOnFailureListener(e -> {
                            holder.tvDeveloper.setText("Developer: Unavailable");
                            holder.tvEmail.setText("Email: Unavailable");
                        });

            } else {
                holder.tvDeveloper.setText("Developer: Unknown");
                holder.tvEmail.setText("Email: Unknown");
            }

            boolean pending = status != null
                    && status.equalsIgnoreCase("pending");

            boolean approved = status != null
                    && status.equalsIgnoreCase("approved");

            holder.btnApprove.setVisibility(
                    pending ? View.VISIBLE : View.GONE
            );

            holder.btnReject.setVisibility(
                    pending ? View.VISIBLE : View.GONE
            );

            holder.btnComplete.setVisibility(
                    approved ? View.VISIBLE : View.GONE
            );

            holder.btnApprove.setOnClickListener(v ->
                    confirmStatusChange(
                            reservationId, "approved"
                    )
            );

            holder.btnReject.setOnClickListener(v ->
                    confirmStatusChange(
                            reservationId, "rejected"
                    )
            );

            holder.btnComplete.setOnClickListener(v ->
                    confirmStatusChange(
                            reservationId, "completed"
                    )
            );
        }

        private void confirmStatusChange(
                String reservationId, String newStatus) {

            new AlertDialog.Builder(ManageReservationsActivity.this)
                    .setTitle("Update Reservation")
                    .setMessage(
                            "Are you sure you want to mark this reservation as "
                                    + newStatus + "?"
                    )
                    .setNegativeButton("Cancel", (dialog, which) ->
                            dialog.dismiss()
                    )
                    .setPositiveButton("Confirm", (dialog, which) ->
                            updateReservationStatus(
                                    reservationId, newStatus
                            )
                    )
                    .show();
        }

        private MaterialButton createButton(String label) {

            MaterialButton button = new MaterialButton(
                    ManageReservationsActivity.this
            );

            button.setText(label);
            button.setTextSize(11);
            button.setTextColor(Color.WHITE);
            button.setAllCaps(false);
            button.setTypeface(
                    androidx.core.content.res.ResourcesCompat.getFont(
                            ManageReservationsActivity.this,
                            R.font.zen_antique
                    )
            );

            button.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#202832")
                    )
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            0,
                            dp(48),
                            1
                    );

            params.setMargins(dp(2), dp(4), dp(2), dp(4));
            button.setLayoutParams(params);

            return button;
        }

        @Override
        public int getItemCount() {
            return reservationList.size();
        }

        class ReservationViewHolder extends RecyclerView.ViewHolder {

            TextView tvBoard, tvDeveloper, tvEmail, tvPurpose, tvStatus;
            MaterialButton btnApprove, btnReject, btnComplete;

            ReservationViewHolder(
                    @NonNull View itemView,
                    TextView tvBoard,
                    TextView tvDeveloper,
                    TextView tvEmail,
                    TextView tvPurpose,
                    TextView tvStatus,
                    MaterialButton btnApprove,
                    MaterialButton btnReject,
                    MaterialButton btnComplete) {

                super(itemView);

                this.tvBoard = tvBoard;
                this.tvDeveloper = tvDeveloper;
                this.tvEmail = tvEmail;
                this.tvPurpose = tvPurpose;
                this.tvStatus = tvStatus;
                this.btnApprove = btnApprove;
                this.btnReject = btnReject;
                this.btnComplete = btnComplete;
            }
        }
    }
}
