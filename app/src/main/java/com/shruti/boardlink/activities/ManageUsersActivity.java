
package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shruti.boardlink.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageUsersActivity extends AppCompatActivity {

    EditText etSearchUsers;
    TextView tvUserCount, tvEmptyUsers;

    LinearLayout layoutUsers;

    MaterialButton btnUsersBack, btnAddUser;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    List<DocumentSnapshot> userList = new ArrayList<>();

    private static final String SECONDARY_APP_NAME =
            "BoardLinkAdminUserCreation";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        etSearchUsers = findViewById(R.id.etSearchUsers);
        tvUserCount = findViewById(R.id.tvUserCount);
        tvEmptyUsers = findViewById(R.id.tvEmptyUsers);
        layoutUsers = findViewById(R.id.layoutUsers);

        btnUsersBack = findViewById(R.id.btnUsersBack);
        btnAddUser = findViewById(R.id.btnAddUser);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnUsersBack.setOnClickListener(v -> finish());

        btnAddUser.setOnClickListener(v -> showAddUserDialog());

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

    // LOAD USERS FROM FIRESTORE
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

    // SEARCH AND DISPLAY USERS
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

    // DISPLAY INDIVIDUAL USER CARD
    private void addUserCard(
            DocumentSnapshot document,
            String fullName,
            String email,
            String role,
            String status) {

        View userCard = LayoutInflater.from(this)
                .inflate(R.layout.item_user, layoutUsers, false);

        TextView tvUserName =
                userCard.findViewById(R.id.tvUserName);

        TextView tvUserEmail =
                userCard.findViewById(R.id.tvUserEmail);

        TextView tvUserRole =
                userCard.findViewById(R.id.tvUserRole);

        TextView tvUserStatus =
                userCard.findViewById(R.id.tvUserStatus);

        MaterialButton btnChangeUserStatus =
                userCard.findViewById(R.id.btnChangeUserStatus);

        MaterialButton btnEditUser =
                userCard.findViewById(R.id.btnEditUser);

        tvUserName.setText(fullName);
        tvUserEmail.setText(email);
        tvUserRole.setText("Role: " + role);

        tvUserStatus.setText(
                "active".equals(status) ? "Active" : status
        );

        String currentUid = firebaseAuth.getCurrentUser().getUid();

        if (!document.getId().equals(currentUid)
                && ("developer".equals(role) || "lab_staff".equals(role))) {

            btnEditUser.setVisibility(View.VISIBLE);

            btnEditUser.setOnClickListener(v ->
                    showEditUserDialog(document));

        } else {
            btnEditUser.setVisibility(View.GONE);
        }

        if (!document.getId().equals(currentUid)
                && ("active".equals(status) || "disabled".equals(status))) {

            btnChangeUserStatus.setVisibility(View.VISIBLE);

            btnChangeUserStatus.setText(
                    "active".equals(status)
                            ? "Disable Account"
                            : "Enable Account"
            );

            btnChangeUserStatus.setOnClickListener(v -> {

                String newStatus = "active".equals(status)
                        ? "disabled"
                        : "active";

                showConfirmStatusDialog(
                        document,
                        newStatus,
                        btnChangeUserStatus
                );
            });

        } else {

            btnChangeUserStatus.setVisibility(View.GONE);
        }

        layoutUsers.addView(userCard);
    }

    // OPEN ADD USER DIALOG

    // OPEN ADD USER DIALOG
    private void showAddUserDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_user, null);

        EditText etNewUserName =
                dialogView.findViewById(R.id.etNewUserName);

        EditText etNewUserEmail =
                dialogView.findViewById(R.id.etNewUserEmail);

        EditText etNewUserPassword =
                dialogView.findViewById(R.id.etNewUserPassword);

        AutoCompleteTextView etNewUserRole =
                dialogView.findViewById(R.id.etNewUserRole);

        MaterialButton btnCreateUser =
                dialogView.findViewById(R.id.btnCreateUser);

        MaterialButton btnCancelAddUser =
                dialogView.findViewById(R.id.btnCancelAddUser);

        // USER ROLE DROPDOWN
        String[] roles = {"developer", "lab_staff"};

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                roles
        );

        etNewUserRole.setAdapter(roleAdapter);
        etNewUserRole.setText("developer", false);

        // CREATE DIALOG
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        // CANCEL BUTTON
        btnCancelAddUser.setOnClickListener(v -> dialog.dismiss());

        // CREATE USER BUTTON
        btnCreateUser.setOnClickListener(v -> {

            String name = etNewUserName.getText()
                    .toString().trim();

            String email = etNewUserEmail.getText()
                    .toString().trim();

            String password = etNewUserPassword.getText()
                    .toString().trim();

            String role = etNewUserRole.getText()
                    .toString().trim();

            // CHECK EMPTY FIELDS
            if (name.isEmpty()
                    || email.isEmpty()
                    || password.isEmpty()
                    || role.isEmpty()) {

                Toast.makeText(this,
                        "Please fill all fields.",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // CHECK EMAIL
            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {

                etNewUserEmail.setError("Enter a valid email");
                return;
            }

            // CHECK PASSWORD
            if (password.length() < 6) {

                etNewUserPassword.setError(
                        "Password must contain at least 6 characters"
                );

                return;
            }

            // CHECK ROLE
            if (!role.equals("developer")
                    && !role.equals("lab_staff")) {

                Toast.makeText(this,
                        "Please select a valid role.",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // PREVENT MULTIPLE CLICKS
            btnCreateUser.setEnabled(false);

            createUserAccount(
                    name,
                    email,
                    password,
                    role,
                    dialog,
                    btnCreateUser
            );
        });

        dialog.show();
    }

    // CREATE AUTHENTICATION ACCOUNT WITHOUT SIGNING OUT ADMIN
    private void createUserAccount(
            String name,
            String email,
            String password,
            String role,
            AlertDialog dialog,
            MaterialButton btnCreateUser) {

        FirebaseApp secondaryApp;

        try {

            secondaryApp = FirebaseApp.getInstance(SECONDARY_APP_NAME);

        } catch (IllegalStateException e) {

            secondaryApp = FirebaseApp.initializeApp(
                    this,
                    FirebaseApp.getInstance().getOptions(),
                    SECONDARY_APP_NAME
            );
        }

        if (secondaryApp == null) {

            btnCreateUser.setEnabled(true);

            Toast.makeText(this,
                    "Unable to initialize account creation.",
                    Toast.LENGTH_LONG).show();

            return;
        }

        FirebaseAuth secondaryAuth =
                FirebaseAuth.getInstance(secondaryApp);

        secondaryAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {

                    if (authResult.getUser() == null) {

                        btnCreateUser.setEnabled(true);

                        Toast.makeText(this,
                                "Unable to create user account.",
                                Toast.LENGTH_LONG).show();

                        return;
                    }

                    String newUid = authResult.getUser().getUid();

                    saveUserProfile(
                            name,
                            email,
                            role,
                            newUid,
                            secondaryAuth,
                            dialog,
                            btnCreateUser
                    );
                })
                .addOnFailureListener(e -> {

                    btnCreateUser.setEnabled(true);

                    Toast.makeText(this,
                            "Account creation failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }



    // SAVE NEW USER PROFILE IN FIRESTORE
    private void saveUserProfile(
            String name,
            String email,
            String role,
            String uid,
            FirebaseAuth secondaryAuth,
            AlertDialog dialog,
            MaterialButton btnCreateUser) {

        Map<String, Object> userData = new HashMap<>();

        userData.put("uid", uid);
        userData.put("fullName", name);
        userData.put("email", email);
        userData.put("role", role);
        userData.put("accountStatus", "active");
        userData.put("createdAt", FieldValue.serverTimestamp());

        firestore.collection("users")
                .document(uid)
                .set(userData)
                .addOnSuccessListener(unused -> {

                    secondaryAuth.signOut();

                    dialog.dismiss();

                    Toast.makeText(this,
                            "User created successfully!",
                            Toast.LENGTH_LONG).show();

                    loadUsers();
                })
                .addOnFailureListener(e -> {

                    // Try to remove the newly created Auth account
                    // if saving its Firestore profile fails.
                    if (secondaryAuth.getCurrentUser() != null) {

                        secondaryAuth.getCurrentUser().delete()
                                .addOnCompleteListener(task -> {

                                    secondaryAuth.signOut();

                                    btnCreateUser.setEnabled(true);

                                    Toast.makeText(this,
                                            "Could not save user profile: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });

                    } else {

                        btnCreateUser.setEnabled(true);

                        Toast.makeText(this,
                                "Could not save user profile: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // OPEN EDIT USER DIALOG
    private void showEditUserDialog(DocumentSnapshot document) {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_edit_user, null);

        EditText etEditUserName =
                dialogView.findViewById(R.id.etEditUserName);

        EditText etEditUserEmail =
                dialogView.findViewById(R.id.etEditUserEmail);

        AutoCompleteTextView etEditUserRole =
                dialogView.findViewById(R.id.etEditUserRole);

        MaterialButton btnSaveUserChanges =
                dialogView.findViewById(R.id.btnSaveUserChanges);

        MaterialButton btnCancelEditUser =
                dialogView.findViewById(R.id.btnCancelEditUser);

        // GET EXISTING USER DETAILS
        String currentName = document.getString("fullName");
        String currentEmail = document.getString("email");
        String currentRole = document.getString("role");

        etEditUserName.setText(currentName);
        etEditUserEmail.setText(currentEmail);

        // ROLE DROPDOWN
        String[] roles = {"developer", "lab_staff"};

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                roles
        );

        etEditUserRole.setAdapter(roleAdapter);
        etEditUserRole.setText(currentRole, false);

        etEditUserRole.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                etEditUserRole.showDropDown();
            }
            return false;
        });

        // CREATE DIALOG
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        // CANCEL BUTTON
        btnCancelEditUser.setOnClickListener(v -> dialog.dismiss());

        // SAVE BUTTON
        btnSaveUserChanges.setOnClickListener(v -> {

            String updatedName = etEditUserName.getText()
                    .toString().trim();

            String updatedRole = etEditUserRole.getText()
                    .toString().trim();

            // VALIDATE NAME
            if (updatedName.isEmpty()) {
                etEditUserName.setError("Enter full name");
                return;
            }

            // VALIDATE ROLE
            if (!updatedRole.equals("developer")
                    && !updatedRole.equals("lab_staff")) {

                Toast.makeText(this,
                        "Please select a valid role.",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            btnSaveUserChanges.setEnabled(false);

            // UPDATE FIRESTORE
            firestore.collection("users")
                    .document(document.getId())
                    .update(
                            "fullName", updatedName,
                            "role", updatedRole
                    )
                    .addOnSuccessListener(unused -> {

                        dialog.dismiss();

                        Toast.makeText(this,
                                "User details updated successfully!",
                                Toast.LENGTH_SHORT).show();

                        loadUsers();
                    })
                    .addOnFailureListener(e -> {

                        btnSaveUserChanges.setEnabled(true);

                        Toast.makeText(this,
                                "Unable to update user: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        });

        dialog.show();
    }

    // SHOW ACCOUNT STATUS CONFIRMATION DIALOG
    private void showConfirmStatusDialog(
            DocumentSnapshot document,
            String newStatus,
            MaterialButton btnChangeUserStatus) {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_confirm_user_status, null);

        TextView tvConfirmStatusMessage =
                dialogView.findViewById(R.id.tvConfirmStatusMessage);

        MaterialButton btnCancelStatusChange =
                dialogView.findViewById(R.id.btnCancelStatusChange);

        MaterialButton btnConfirmStatusChange =
                dialogView.findViewById(R.id.btnConfirmStatusChange);

        String message;

        if ("disabled".equals(newStatus)) {
            message = "Are you sure you want to disable this user's account? "
                    + "The user will lose access to BoardLink.";
        } else {
            message = "Are you sure you want to enable this user's account? "
                    + "The user will regain access to BoardLink.";
        }

        tvConfirmStatusMessage.setText(message);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        btnCancelStatusChange.setOnClickListener(v ->
                dialog.dismiss());

        btnConfirmStatusChange.setOnClickListener(v -> {

            btnConfirmStatusChange.setEnabled(false);

            firestore.collection("users")
                    .document(document.getId())
                    .update("accountStatus", newStatus)
                    .addOnSuccessListener(unused -> {

                        dialog.dismiss();

                        Toast.makeText(this,
                                "Account "
                                        + ("active".equals(newStatus)
                                        ? "enabled" : "disabled")
                                        + " successfully!",
                                Toast.LENGTH_SHORT).show();

                        loadUsers();
                    })
                    .addOnFailureListener(e -> {

                        btnConfirmStatusChange.setEnabled(true);

                        Toast.makeText(this,
                                "Unable to update account: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        });

        dialog.show();
    }
}
