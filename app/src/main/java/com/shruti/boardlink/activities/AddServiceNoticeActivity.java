
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.DatePickerDialog;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shruti.boardlink.R;

import java.util.HashMap;
import java.util.Map;

public class AddServiceNoticeActivity extends AppCompatActivity {

    private EditText etNoticeTitle, etNoticeMessage;
    private EditText etNoticeDate, etNoticeType;
    private TextView tvAddNoticeTitle;
    private MaterialButton btnSaveServiceNotice;

    private FirebaseFirestore db;

    private String noticeId;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_service_notice);

        etNoticeTitle = findViewById(R.id.etNoticeTitle);
        etNoticeMessage = findViewById(R.id.etNoticeMessage);
        etNoticeDate = findViewById(R.id.etNoticeDate);
        etNoticeDate.setOnClickListener(v -> openDatePicker());
        etNoticeType = findViewById(R.id.etNoticeType);

        tvAddNoticeTitle = findViewById(R.id.tvAddNoticeTitle);
        btnSaveServiceNotice = findViewById(R.id.btnSaveServiceNotice);
        MaterialButton btnCancelServiceNotice =
                findViewById(R.id.btnCancelServiceNotice);

        db = FirebaseFirestore.getInstance();

        noticeId = getIntent().getStringExtra("noticeId");

        if (noticeId != null && !noticeId.isEmpty()) {
            isEditMode = true;
            tvAddNoticeTitle.setText("Edit Service Notice");
            btnSaveServiceNotice.setText("Update Notice");
            loadNoticeDetails();
        }

        btnSaveServiceNotice.setOnClickListener(v -> saveNotice());

        btnCancelServiceNotice.setOnClickListener(v -> finish());
    }

    private void loadNoticeDetails() {

        db.collection("serviceNotices")
                .document(noticeId)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        etNoticeTitle.setText(document.getString("title"));
                        etNoticeMessage.setText(document.getString("message"));
                        etNoticeDate.setText(document.getString("noticeDate"));
                        etNoticeType.setText(document.getString("noticeType"));

                    } else {
                        Toast.makeText(this,
                                "Notice not found.",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Unable to load notice: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }

    private void saveNotice() {

        String title = etNoticeTitle.getText().toString().trim();
        String message = etNoticeMessage.getText().toString().trim();
        String date = etNoticeDate.getText().toString().trim();
        String type = etNoticeType.getText().toString().trim();

        if (title.isEmpty()) {
            etNoticeTitle.setError("Enter notice title");
            etNoticeTitle.requestFocus();
            return;
        }

        if (message.isEmpty()) {
            etNoticeMessage.setError("Enter notice message");
            etNoticeMessage.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            etNoticeDate.setError("Enter notice date");
            etNoticeDate.requestFocus();
            return;
        }

        if (type.isEmpty()) {
            etNoticeType.setError("Enter notice type");
            etNoticeType.requestFocus();
            return;
        }

        Map<String, Object> notice = new HashMap<>();

        notice.put("title", title);
        notice.put("message", message);
        notice.put("noticeDate", date);
        notice.put("noticeType", type);

        if (isEditMode) {

            notice.put("noticeId", noticeId);

            db.collection("serviceNotices")
                    .document(noticeId)
                    .update(notice)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(this,
                                "Service notice updated successfully.",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Update failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );

        } else {

            String newNoticeId =
                    db.collection("serviceNotices").document().getId();

            notice.put("noticeId", newNoticeId);

            db.collection("serviceNotices")
                    .document(newNoticeId)
                    .set(notice)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(this,
                                "Service notice added successfully.",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Save failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show()
                    );
        }
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    SimpleDateFormat dateFormat =
                            new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

                    String formattedDate = dateFormat.format(selectedDate.getTime());

                    etNoticeDate.setText(formattedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }
}
