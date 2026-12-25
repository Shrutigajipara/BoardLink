
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shruti.boardlink.R;

import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    EditText etSearchUsers;
    TextView tvUserCount, tvEmptyUsers;
    LinearLayout layoutUsers;
    MaterialButton btnUsersBack;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    List<DocumentSnapshot> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        etSearchUsers = findViewById(R.id.etSearchUsers);
        tvUserCount = findViewById(R.id.tvUserCount);
        tvEmptyUsers = findViewById(R.id.tvEmptyUsers);
        layoutUsers = findViewById(R.id.layoutUsers);
        btnUsersBack = findViewById(R.id.btnUsersBack);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnUsersBack.setOnClickListener(v -> finish());

        etSearchUsers.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                displayUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadUsers();
    }

    private void loadUsers() {

        if (firebaseAuth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Please login again.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvUserCount.setText("Loading users...");

        firestore.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    userList.clear();
                    userList.addAll(querySnapshot.getDocuments());

                    tvUserCount.setText(
                            "Registered Users (" + userList.size() + ")"
                    );

                    displayUsers(etSearchUsers.getText().toString());
                })
                .addOnFailureListener(e -> {

                    tvUserCount.setText("Unable to load users");

                    tvEmptyUsers.setText(
                            "Could not load users. Please check your connection."
                    );
                    tvEmptyUsers.setVisibility(View.VISIBLE);

                    Toast.makeText(this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void displayUsers(String searchText) {

        layoutUsers.removeAllViews();

        String search = searchText.toLowerCase().trim();
        int visibleCount = 0;

        for (DocumentSnapshot document : userList) {

            String fullName = document.getString("fullName");
            String email = document.getString("email");
            String role = document.getString("role");
            String status = document.getString("accountStatus");

            if (fullName == null) fullName = "Unknown User";
            if (email == null) email = "No email";
            if (role == null) role = "Unknown";
            if (status == null) status = "Unknown";

            if (!fullName.toLowerCase().contains(search)
                    && !email.toLowerCase().contains(search)) {
                continue;
            }

            visibleCount++;

            addUserCard(document, fullName, email, role, status);
        }

        if (visibleCount == 0) {
            tvEmptyUsers.setText(
                    search.isEmpty()
                            ? "No users found."
                            : "No matching users found."
            );
            tvEmptyUsers.setVisibility(View.VISIBLE);
        } else {
            tvEmptyUsers.setVisibility(View.GONE);
        }
    }


    private void addUserCard(
            DocumentSnapshot document,
            String fullName,
            String email,
            String role,
            String status) {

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
        card.setCardBackgroundColor(getColor(R.color.primary));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(18, 18, 18, 18);

        TextView nameView = createTextView(fullName, 18, true);
        TextView emailView = createTextView("Email: " + email, 13, false);
        TextView roleView = createTextView("Role: " + role, 14, true);
        TextView statusView = createTextView(
                "Account Status: " + status, 13, false
        );

        content.addView(nameView);
        content.addView(emailView);
        content.addView(roleView);
        content.addView(statusView);

        // Do not allow an Admin to change their own account status
        String currentUid = firebaseAuth.getCurrentUser().getUid();

        if (!document.getId().equals(currentUid)
                && ("active".equals(status) || "disabled".equals(status))) {

            MaterialButton statusButton = new MaterialButton(this);

            statusButton.setText(
                    "active".equals(status)
                            ? "Disable Account"
                            : "Enable Account"
            );

            statusButton.setTextColor(getColor(R.color.primary));
            statusButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            getColor(R.color.accent)
                    )
            );

            statusButton.setTypeface(
                    ResourcesCompat.getFont(this, R.font.zen_antique)
            );

            content.addView(statusButton);

            statusButton.setOnClickListener(v -> {

                String newStatus = "active".equals(status)
                        ? "disabled"
                        : "active";

                statusButton.setEnabled(false);

                firestore.collection("users")
                        .document(document.getId())
                        .update("accountStatus", newStatus)
                        .addOnSuccessListener(unused -> {

                            Toast.makeText(
                                    this,
                                    "Account " + newStatus + " successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadUsers();
                        })
                        .addOnFailureListener(e -> {

                            statusButton.setEnabled(true);

                            Toast.makeText(
                                    this,
                                    "Unable to update account: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        });
            });
        }

        card.addView(content);
        layoutUsers.addView(card);
    }


    private TextView createTextView(
            String text,
            float size,
            boolean bold) {

        TextView textView = new TextView(this);

        textView.setText(text);
        textView.setTextSize(size);
        textView.setTextColor(getColor(R.color.white));
        textView.setPadding(0, 4, 0, 4);

        textView.setTypeface(
                ResourcesCompat.getFont(this, R.font.zen_antique),
                bold ? android.graphics.Typeface.BOLD
                        : android.graphics.Typeface.NORMAL
        );

        return textView;
    }
}
