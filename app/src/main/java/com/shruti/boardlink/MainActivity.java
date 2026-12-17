
package com.shruti.boardlink;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.shruti.boardlink.activities.ApiTestActivity;
import androidx.appcompat.app.AppCompatActivity;

import com.shruti.boardlink.activities.LoginActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

/*        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();

        }, 3000);*/

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    ApiTestActivity.class
            );

            startActivity(intent);
            finish();

        }, 2000);
    }
}
