
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import android.graphics.Typeface;
import android.graphics.Color;

import com.google.android.material.card.MaterialCardView;

public class ServiceNoticesActivity extends AppCompatActivity {

    private LinearLayout layoutServiceNotices;
    private TextView tvServiceNoticeCount;
    private TextView tvServiceNoticesEmpty;

    private FirebaseFirestore db;

    private Typeface zenFont;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_notices);

        layoutServiceNotices = findViewById(R.id.layoutServiceNotices);
        tvServiceNoticeCount = findViewById(R.id.tvServiceNoticeCount);
        tvServiceNoticesEmpty = findViewById(R.id.tvServiceNoticesEmpty);

        db = FirebaseFirestore.getInstance();
        zenFont = ResourcesCompat.getFont(this, R.font.zen_antique);

        loadServiceNotices();
    }

    private void loadServiceNotices() {

        db.collection("serviceNotices")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    layoutServiceNotices.removeAllViews();

                    int count = queryDocumentSnapshots.size();

                    tvServiceNoticeCount.setText("Total Notices: " + count);

                    if (count == 0) {
                        tvServiceNoticesEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvServiceNoticesEmpty.setVisibility(View.GONE);

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {

                        String title = document.getString("title");
                        String message = document.getString("message");
                        String noticeDate = document.getString("noticeDate");
                        String noticeType = document.getString("noticeType");

                        addNoticeCard(
                                title,
                                message,
                                noticeDate,
                                noticeType
                        );
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Unable to load service notices: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void addNoticeCard(String title, String message,
                               String noticeDate, String noticeType) {

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);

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
                "Notice Type: " + safeText(noticeType),
                13,
                "#B28B50"
        );

        TextView tvTitle = createText(
                safeText(title),
                19,
                "#202832"
        );
        tvTitle.setTypeface(zenFont, Typeface.BOLD);
        tvTitle.setPadding(0, 8, 0, 8);

        TextView tvMessage = createText(
                safeText(message),
                14,
                "#202832"
        );

        TextView tvDate = createText(
                "Date: " + safeText(noticeDate),
                12,
                "#99000000"
        );
        tvDate.setPadding(0, 12, 0, 0);

        content.addView(tvType);
        content.addView(tvTitle);
        content.addView(tvMessage);
        content.addView(tvDate);

        card.addView(content);
        layoutServiceNotices.addView(card);
    }

    private TextView createText(String value, int size, String color) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(Color.parseColor(color));
        textView.setFontFeatureSettings("kern");

        if (zenFont != null) {
            textView.setTypeface(zenFont);
        }

        return textView;
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not specified"
                : value;
    }
}
