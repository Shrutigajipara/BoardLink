
package com.shruti.boardlink.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import java.util.List;

public class ManageBoardsActivity extends AppCompatActivity {

    MaterialButton btnAddBoard;
    TextView tvBoardsCount, tvBoardsEmpty;
    RecyclerView rvBoards;

    FirebaseFirestore firestore;

    ArrayList<QueryDocumentSnapshot> boardList;
    BoardAdapter boardAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_boards);

        btnAddBoard = findViewById(R.id.btnAddBoard);
        tvBoardsCount = findViewById(R.id.tvBoardsCount);
        tvBoardsEmpty = findViewById(R.id.tvBoardsEmpty);
        rvBoards = findViewById(R.id.rvBoards);

        firestore = FirebaseFirestore.getInstance();

        boardList = new ArrayList<>();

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

                    boardList.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        boardList.add(document);
                    }

                    int totalBoards = boardList.size();

                    tvBoardsCount.setText("Boards (" + totalBoards + ")");

                    if (totalBoards == 0) {
                        tvBoardsEmpty.setVisibility(View.VISIBLE);
                        rvBoards.setVisibility(View.GONE);
                    } else {
                        tvBoardsEmpty.setVisibility(View.GONE);
                        rvBoards.setVisibility(View.VISIBLE);
                    }

                    boardAdapter.notifyDataSetChanged();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Unable to load boards: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }
}
