
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

public class ManageServiceNoticesActivity extends AppCompatActivity {

    private LinearLayout layoutAdminNotices;
    private TextView tvAdminNoticeCount;
    private TextView tvAdminNoticesEmpty;

    private FirebaseFirestore db;
    private Typeface zenFont;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_service_notices);

        layoutAdminNotices = findViewById(R.id.layoutAdminNotices);
        tvAdminNoticeCount = findViewById(R.id.tvAdminNoticeCount);
        tvAdminNoticesEmpty = findViewById(R.id.tvAdminNoticesEmpty);

        db = FirebaseFirestore.getInstance();
        zenFont = ResourcesCompat.getFont(this, R.font.zen_antique);

        findViewById(R.id.btnAddServiceNotice).setOnClickListener(v -> {
            Intent intent = new Intent(
                    ManageServiceNoticesActivity.this,
                    AddServiceNoticeActivity.class
            );
            startActivity(intent);
        });

        loadNotices();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotices();
    }

    private void loadNotices() {

        db.collection("serviceNotices")
                .get()
                .addOnSuccessListener(snapshot -> {

                    layoutAdminNotices.removeAllViews();

                    int count = snapshot.size();
                    tvAdminNoticeCount.setText("Total Notices: " + count);

                    if (count == 0) {
                        tvAdminNoticesEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvAdminNoticesEmpty.setVisibility(View.GONE);

                    for (QueryDocumentSnapshot document : snapshot) {

                        String noticeId = document.getId();
                        String title = document.getString("title");
                        String message = document.getString("message");
                        String date = document.getString("noticeDate");
                        String type = document.getString("noticeType");

                        addNoticeCard(
                                noticeId,
                                title,
                                message,
                                date,
                                type
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Unable to load notices: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void addNoticeCard(String noticeId, String title,
                               String message, String date, String type) {

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 18);

        card.setLayoutParams(cardParams);
        card.setRadius(16);
        card.setCardElevation(3);
        card.setCardBackgroundColor(Color.WHITE);
        card.setStrokeWidth(2);
        card.setStrokeColor(Color.parseColor("#B28B50"));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(18, 18, 18, 18);

        TextView tvType = createText(
                "Type: " + safeText(type), 13, "#B28B50"
        );

        TextView tvTitle = createText(
                safeText(title), 18, "#202832"
        );
        tvTitle.setTypeface(zenFont, Typeface.BOLD);

        TextView tvMessage = createText(
                safeText(message), 14, "#202832"
        );

        TextView tvDate = createText(
                "Date: " + safeText(date), 12, "#99000000"
        );

        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

        MaterialButton btnEdit = new MaterialButton(this);
        btnEdit.setText("Edit");
        btnEdit.setTextColor(Color.WHITE);
        btnEdit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#202832")
                )
        );
        btnEdit.setTypeface(zenFont);

        MaterialButton btnDelete = new MaterialButton(this);
        btnDelete.setText("Delete");
        btnDelete.setTextColor(Color.WHITE);
        btnDelete.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#B28B50")
                )
        );
        btnDelete.setTypeface(zenFont);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        buttonParams.setMargins(0, 12, 8, 0);
        btnEdit.setLayoutParams(buttonParams);

        LinearLayout.LayoutParams deleteParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );
        deleteParams.setMargins(8, 12, 0, 0);
        btnDelete.setLayoutParams(deleteParams);

        buttonLayout.addView(btnEdit);
        buttonLayout.addView(btnDelete);

        content.addView(tvType);
        content.addView(tvTitle);
        content.addView(tvMessage);
        content.addView(tvDate);
        content.addView(buttonLayout);

        card.addView(content);
        layoutAdminNotices.addView(card);

        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ManageServiceNoticesActivity.this,
                    AddServiceNoticeActivity.class
            );

            intent.putExtra("noticeId", noticeId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDelete(noticeId));
    }

    private void confirmDelete(String noticeId) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Notice")
                .setMessage("Are you sure you want to delete this service notice?")
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Delete", (dialog, which) -> {

                    db.collection("serviceNotices")
                            .document(noticeId)
                            .delete()
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        this,
                                        "Service notice deleted successfully.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                loadNotices();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "Delete failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .show();
    }

    private TextView createText(String value, int size, String color) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(Color.parseColor(color));

        if (zenFont != null) {
            textView.setTypeface(zenFont);
        }

        textView.setPadding(0, 5, 0, 5);

        return textView;
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not specified"
                : value;
    }
}
