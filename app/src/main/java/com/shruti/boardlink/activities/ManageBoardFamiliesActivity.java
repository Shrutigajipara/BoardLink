package com.shruti.boardlink.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.shruti.boardlink.R;
import com.shruti.boardlink.adapters.BoardFamilyAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ManageBoardFamiliesActivity extends AppCompatActivity {

    EditText etFamilyName, etFamilyManufacturer, etFamilyDescription;
    EditText etFamilySearch;

    MaterialButton btnSaveFamily;

    TextView tvFamilyCount, tvFamiliesEmpty;
    RecyclerView rvBoardFamilies;

    FirebaseFirestore firestore;

    List<QueryDocumentSnapshot> familyList;
    List<QueryDocumentSnapshot> allFamilyList;

    BoardFamilyAdapter familyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_board_families);

        etFamilyName = findViewById(R.id.etFamilyName);
        etFamilyManufacturer = findViewById(R.id.etFamilyManufacturer);
        etFamilyDescription = findViewById(R.id.etFamilyDescription);
        etFamilySearch = findViewById(R.id.etFamilySearch);

        btnSaveFamily = findViewById(R.id.btnSaveFamily);
        tvFamilyCount = findViewById(R.id.tvFamilyCount);
        tvFamiliesEmpty = findViewById(R.id.tvFamiliesEmpty);
        rvBoardFamilies = findViewById(R.id.rvBoardFamilies);

        firestore = FirebaseFirestore.getInstance();

        familyList = new ArrayList<>();
        allFamilyList = new ArrayList<>();

        familyAdapter = new BoardFamilyAdapter(
                familyList,
                this::loadFamilies
        );

        rvBoardFamilies.setLayoutManager(new LinearLayoutManager(this));
        rvBoardFamilies.setAdapter(familyAdapter);

        etFamilySearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                applyFamilySearch(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        btnSaveFamily.setOnClickListener(v -> saveFamily());

        loadFamilies();
    }

    private void saveFamily() {

        String name = etFamilyName.getText().toString().trim();
        String manufacturer = etFamilyManufacturer.getText().toString().trim();
        String description = etFamilyDescription.getText().toString().trim();

        if (name.isEmpty()) {
            etFamilyName.setError("Enter family name");
            etFamilyName.requestFocus();
            return;
        }

        if (manufacturer.isEmpty()) {
            etFamilyManufacturer.setError("Enter manufacturer");
            etFamilyManufacturer.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etFamilyDescription.setError("Enter description");
            etFamilyDescription.requestFocus();
            return;
        }

        btnSaveFamily.setEnabled(false);

        // Check existing family names before saving.
        firestore.collection("boardFamilies")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    String enteredName = name.toLowerCase(Locale.ROOT);

                    for (QueryDocumentSnapshot document : querySnapshot) {

                        String existingName = document.getString("familyName");

                        if (existingName != null
                                && existingName.trim().toLowerCase(Locale.ROOT)
                                .equals(enteredName)) {

                            etFamilyName.setError("This family name already exists");
                            etFamilyName.requestFocus();

                            btnSaveFamily.setEnabled(true);

                            Toast.makeText(this,
                                    "Board family already exists!",
                                    Toast.LENGTH_SHORT).show();

                            return;
                        }
                    }

                    addFamily(name, manufacturer, description);
                })
                .addOnFailureListener(e -> {

                    btnSaveFamily.setEnabled(true);

                    Toast.makeText(this,
                            "Unable to check duplicate family: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void addFamily(
            String name,
            String manufacturer,
            String description) {

        Map<String, Object> family = new HashMap<>();

        family.put("familyName", name);
        family.put("manufacturer", manufacturer);
        family.put("description", description);
        family.put("createdAt", System.currentTimeMillis());

        firestore.collection("boardFamilies")
                .add(family)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this,
                            "Board family added successfully!",
                            Toast.LENGTH_SHORT).show();

                    etFamilyName.setText("");
                    etFamilyManufacturer.setText("");
                    etFamilyDescription.setText("");

                    btnSaveFamily.setEnabled(true);

                    loadFamilies();
                })
                .addOnFailureListener(e -> {

                    btnSaveFamily.setEnabled(true);

                    Toast.makeText(this,
                            "Failed to add family: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void loadFamilies() {

        firestore.collection("boardFamilies")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    allFamilyList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        allFamilyList.add(document);
                    }

                    applyFamilySearch(etFamilySearch.getText().toString());
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Unable to load board families: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void applyFamilySearch(String searchText) {

        String query = searchText.trim().toLowerCase(Locale.ROOT);

        familyList.clear();

        for (QueryDocumentSnapshot family : allFamilyList) {

            String familyName = family.getString("familyName");
            String manufacturer = family.getString("manufacturer");

            if (familyName == null) familyName = "";
            if (manufacturer == null) manufacturer = "";

            if (familyName.toLowerCase(Locale.ROOT).contains(query)
                    || manufacturer.toLowerCase(Locale.ROOT).contains(query)) {

                familyList.add(family);
            }
        }

        tvFamilyCount.setText(
                "Total Families: " + allFamilyList.size()
                        + " | Showing: " + familyList.size()
        );

        if (allFamilyList.isEmpty()) {
            tvFamiliesEmpty.setText("No board families available.");
        } else {
            tvFamiliesEmpty.setText("No matching board families found.");
        }

        tvFamiliesEmpty.setVisibility(
                familyList.isEmpty() ? View.VISIBLE : View.GONE
        );

        familyAdapter.notifyDataSetChanged();
    }
}