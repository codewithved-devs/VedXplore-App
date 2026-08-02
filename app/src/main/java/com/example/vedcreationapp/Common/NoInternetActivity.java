package com.example.vedcreationapp.Common;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.vedcreationapp.HomeActivity;
import com.example.vedcreationapp.R;

import android.content.Intent;
import android.widget.Button;


public class NoInternetActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_no_internet);

        Button btnRetry = findViewById(R.id.btnRetry);
        btnRetry.setOnClickListener(v -> {
            if (NetworkDetails.isConnectedToInternet(NoInternetActivity.this)) {
                // Go back to MainActivity after retry
                startActivity(new Intent(NoInternetActivity.this, HomeActivity.class));
                finish();
            }
        });
    }
}