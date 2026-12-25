
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Typeface;
import android.graphics.Color;
import android.util.TypedValue;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.Timestamp;
import com.shruti.boardlink.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MyReservationsActivity extends AppCompatActivity {

    TextView tvReservationsCount, tvReservationsEmpty;
    RecyclerView rvMyReservations;

    FirebaseFirestore firestore;
    ArrayList<QueryDocumentSnapshot> reservationList;
    ReservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        tvReservationsCount = findViewById(R.id.tvReservationsCount);
        tvReservationsEmpty = findViewById(R.id.tvReservationsEmpty);
        rvMyReservations = findViewById(R.id.rvMyReservations);

        firestore = FirebaseFirestore.getInstance();
        reservationList = new ArrayList<>();

        rvMyReservations.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new ReservationAdapter();
        rvMyReservations.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservations();
    }

    private void loadReservations() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(
                    this,
                    "Please log in again.",
                    Toast.LENGTH_SHORT
            ).show();
            finish();
            return;
        }

        firestore.collection("reservations")
                .whereEqualTo("developerId", user.getUid())
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    reservationList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        reservationList.add(document);
                    }

                    tvReservationsCount.setText(
                            "My Requests (" + reservationList.size() + ")"
                    );

                    if (reservationList.isEmpty()) {
                        tvReservationsEmpty.setVisibility(View.VISIBLE);
                        rvMyReservations.setVisibility(View.GONE);
                    } else {
                        tvReservationsEmpty.setVisibility(View.GONE);
                        rvMyReservations.setVisibility(View.VISIBLE);
                    }

                    adapter.notifyDataSetChanged();

                })
                .addOnFailureListener(e -> Toast.makeText(
                        this,
                        "Unable to load reservations: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
    }

    private class ReservationAdapter
            extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

        @NonNull
        @Override
        public ReservationViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {

            MaterialCardView card = new MaterialCardView(
                    MyReservationsActivity.this
            );

            RecyclerView.LayoutParams cardParams =
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(
                    dp(8), dp(8), dp(8), dp(8)
            );

            card.setLayoutParams(cardParams);
            card.setRadius(dp(14));
            card.setCardElevation(dp(3));
            card.setStrokeWidth(dp(1));
            card.setStrokeColor(Color.parseColor("#B28B50"));
            card.setCardBackgroundColor(Color.WHITE);

            LinearLayout content = new LinearLayout(
                    MyReservationsActivity.this
            );

            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(16), dp(16), dp(16), dp(16));

            card.addView(content);

            TextView tvBoardName = createTextView(19, true);
            TextView tvPurpose = createTextView(14, false);
            TextView tvStatus = createTextView(15, true);
            TextView tvDate = createTextView(13, false);

            content.addView(tvBoardName);
            content.addView(tvPurpose);
            content.addView(tvStatus);
            content.addView(tvDate);

            return new ReservationViewHolder(
                    card,
                    tvBoardName,
                    tvPurpose,
                    tvStatus,
                    tvDate
            );
        }

        @Override
        public void onBindViewHolder(
                @NonNull ReservationViewHolder holder, int position) {

            QueryDocumentSnapshot reservation =
                    reservationList.get(position);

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

        class ReservationViewHolder extends RecyclerView.ViewHolder {

            TextView tvBoardName, tvPurpose, tvStatus, tvDate;

            ReservationViewHolder(
                    @NonNull View itemView,
                    TextView tvBoardName,
                    TextView tvPurpose,
                    TextView tvStatus,
                    TextView tvDate) {

                super(itemView);

                this.tvBoardName = tvBoardName;
                this.tvPurpose = tvPurpose;
                this.tvStatus = tvStatus;
                this.tvDate = tvDate;
            }
        }
    }

    private TextView createTextView(int size, boolean bold) {

        TextView textView = new TextView(this);

        textView.setTextColor(Color.parseColor("#202832"));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);

        if (bold) {
            textView.setTypeface(
                    ResourcesCompat.getFont(this, R.font.zen_antique),
                    Typeface.BOLD
            );
        } else {
            textView.setTypeface(
                    ResourcesCompat.getFont(this, R.font.zen_antique)
            );
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(8);
        textView.setLayoutParams(params);

        return textView;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        );
    }
}
