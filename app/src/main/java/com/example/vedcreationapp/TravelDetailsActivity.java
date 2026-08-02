package com.example.vedcreationapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TravelDetailsActivity extends AppCompatActivity {

    ImageView imageView;
    TextView nameView, destinationView, descView, priceView, ratingView, daysView;
    Button bookBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel_details);

        imageView = findViewById(R.id.detailImage);
        nameView = findViewById(R.id.detailName);
        destinationView = findViewById(R.id.detailDestination);
        descView = findViewById(R.id.detailDesc);
        priceView = findViewById(R.id.detailPrice);
        ratingView = findViewById(R.id.detailRating);
        daysView = findViewById(R.id.detailDays);
        bookBtn = findViewById(R.id.detailBookBtn);

        // Get data from intent
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            int imageRes = bundle.getInt("image");
            String name = bundle.getString("name");
            String destination = bundle.getString("destination");
            String desc = bundle.getString("desc");
            String price = bundle.getString("price");
            String rating = bundle.getString("rating");
            String days = bundle.getString("days");

            imageView.setImageResource(imageRes);
            nameView.setText(name);
            destinationView.setText(destination);
            descView.setText(desc);
            priceView.setText("₹" + price);
            ratingView.setText("⭐ " + rating);
            daysView.setText("⏱ " + days + " Days");
        }

        bookBtn.setOnClickListener(v -> {
            // Optional booking logic here
        });
    }
}
