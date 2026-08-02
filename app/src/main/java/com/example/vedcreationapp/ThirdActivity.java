package com.example.vedcreationapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.vedcreationapp.Common.NetworkChangeReceiver;

public class ThirdActivity extends AppCompatActivity {

    private NetworkChangeReceiver networkChangeReceiver = new NetworkChangeReceiver();
    private TextView banner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_third);

        banner = findViewById(R.id.bannerText);

        NetworkChangeReceiver.setNetworkChangeListener(isConnected -> {
            if (isConnected) {
                banner.setBackgroundColor(getResources().getColor(android.R.color.holo_green_dark));
                banner.setText("Internet Connected ✅");
                banner.setVisibility(View.VISIBLE);
            } else {
                banner.setBackgroundColor(getResources().getColor(android.R.color.holo_red_dark));
                banner.setText("No Internet ❌");
                banner.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(networkChangeReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(networkChangeReceiver);
    }
}