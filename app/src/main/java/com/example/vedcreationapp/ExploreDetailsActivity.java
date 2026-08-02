package com.example.vedcreationapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ExploreDetailsActivity extends AppCompatActivity {
    private TextView detailName, detailPrice;
    private ImageView detailImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore_details);

        detailName = findViewById(R.id.detailTitle);
        detailPrice = findViewById(R.id.detailPrice);
        detailImage = findViewById(R.id.detailImage);

        Intent intent = getIntent();
        detailName.setText(intent.getStringExtra("placeName"));
        detailPrice.setText(intent.getStringExtra("price"));
        detailImage.setImageResource(intent.getIntExtra("imageRes", R.drawable.ic_launcher_background));
    }
}
