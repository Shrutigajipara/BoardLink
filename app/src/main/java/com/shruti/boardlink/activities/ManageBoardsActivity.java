
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.shruti.boardlink.R;

import java.util.ArrayList;
import java.util.Locale;

public class ManageBoardsActivity extends AppCompatActivity {

    MaterialButton btnAddBoard;
    TextView tvBoardsCount, tvBoardsEmpty;
    EditText etSearchBoards;
    Spinner spBoardStatusFilter;
    RecyclerView rvBoards;

    FirebaseFirestore firestore;

    ArrayList<QueryDocumentSnapshot> boardList;
    ArrayList<QueryDocumentSnapshot> allBoardsList;

    BoardAdapter boardAdapter;

    String selectedStatus = "All";
    String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_boards);

        btnAddBoard = findViewById(R.id.btnAddBoard);
        tvBoardsCount = findViewById(R.id.tvBoardsCount);
        tvBoardsEmpty = findViewById(R.id.tvBoardsEmpty);
        etSearchBoards = findViewById(R.id.etSearchBoards);
        spBoardStatusFilter = findViewById(R.id.spBoardStatusFilter);
        rvBoards = findViewById(R.id.rvBoards);

        firestore = FirebaseFirestore.getInstance();

        boardList = new ArrayList<>();
        allBoardsList = new ArrayList<>();

        rvBoards.setLayoutManager(new LinearLayoutManager(this));

        boardAdapter = new BoardAdapter(
                boardList,
                this::loadBoards
        );

        rvBoards.setAdapter(boardAdapter);

        btnAddBoard.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ManageBoardsActivity.this,
                    AddBoardActivity.class
            );
            startActivity(intent);
        });

        setupStatusFilter();
        setupSearch();
    }

    private void setupSearch() {

        etSearchBoards.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                searchQuery = s.toString();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupStatusFilter() {

        String[] statusOptions = {
                "All",
                "Available",
                "Reserved",
                "Maintenance"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statusOptions
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spBoardStatusFilter.setAdapter(spinnerAdapter);

        spBoardStatusFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        selectedStatus = statusOptions[position];
                        applyFilters();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBoards();
    }

    private void loadBoards() {

        firestore.collection("boards")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    allBoardsList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        allBoardsList.add(document);
                    }

                    applyFilters();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Unable to load boards: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

    private void applyFilters() {

        boardList.clear();

        String query = searchQuery.trim().toLowerCase(Locale.ROOT);

        for (QueryDocumentSnapshot document : allBoardsList) {

            String boardName = getValue(document, "boardName");
            String boardFamily = getValue(document, "boardFamily");
            String manufacturer = getValue(document, "manufacturer");
            String model = getValue(document, "model");
            String protocol = getValue(document, "protocol");
            String status = getValue(document, "status");

            boolean matchesSearch =
                    boardName.toLowerCase(Locale.ROOT).contains(query)
                            || boardFamily.toLowerCase(Locale.ROOT).contains(query)
                            || manufacturer.toLowerCase(Locale.ROOT).contains(query)
                            || model.toLowerCase(Locale.ROOT).contains(query)
                            || protocol.toLowerCase(Locale.ROOT).contains(query);

            boolean matchesStatus =
                    selectedStatus.equalsIgnoreCase("All")
                            || status.equalsIgnoreCase(selectedStatus);

            if (matchesSearch && matchesStatus) {
                boardList.add(document);
            }
        }

        int totalBoards = allBoardsList.size();
        int matchingBoards = boardList.size();

        if (query.isEmpty() && selectedStatus.equalsIgnoreCase("All")) {

            tvBoardsCount.setText("Boards (" + totalBoards + ")");

        } else {

            tvBoardsCount.setText(
                    "Boards (" + matchingBoards + "/" + totalBoards + ")"
            );
        }

        if (matchingBoards == 0) {

            tvBoardsEmpty.setVisibility(View.VISIBLE);
            rvBoards.setVisibility(View.GONE);

            if (totalBoards == 0) {
                tvBoardsEmpty.setText("No boards available.");
            } else {
                tvBoardsEmpty.setText("No matching boards found.");
            }

        } else {

            tvBoardsEmpty.setVisibility(View.GONE);
            rvBoards.setVisibility(View.VISIBLE);
        }

        boardAdapter.notifyDataSetChanged();
    }

    private String getValue(
            QueryDocumentSnapshot document,
            String field
    ) {

        String value = document.getString(field);

        return value == null ? "" : value;
    }
}
