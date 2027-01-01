
package com.shruti.boardlink.activities;

import android.widget.Toast;
import android.os.Bundle;
import android.widget.TextView;
import com.google.firebase.FirebaseApp;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.shruti.boardlink.R;
import com.shruti.boardlink.viewmodels.BoardViewModel;


public class ApiTestActivity extends AppCompatActivity {

    private BoardViewModel boardViewModel;

    private MaterialButton btnLoadPosts;
    private TextView tvApiResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            FirebaseApp.getInstance();

            Toast.makeText(
                    this,
                    "Firebase Connected Successfully!",
                    Toast.LENGTH_LONG
            ).show();

        } catch (IllegalStateException e) {

            Toast.makeText(
                    this,
                    "Firebase Initialization Failed!",
                    Toast.LENGTH_LONG
            ).show();
        }
        setContentView(R.layout.activity_api_test);

        btnLoadPosts = findViewById(R.id.btnLoadPosts);
        tvApiResult = findViewById(R.id.tvApiResult);

        boardViewModel = new ViewModelProvider(this)
                .get(BoardViewModel.class);

        btnLoadPosts.setOnClickListener(v -> {
            tvApiResult.setText("Loading...");
            boardViewModel.loadPosts();
        });

        boardViewModel.getPosts().observe(this, posts -> {
            if (posts != null) {
                tvApiResult.setText(
                        "API Connected Successfully!\n\n"
                                + "Total Posts Received: " + posts.size()
                );
            }
        });

        boardViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                tvApiResult.setText("API Failed!\n" + error);
            }
        });
    }
}
