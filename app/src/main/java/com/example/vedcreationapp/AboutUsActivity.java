package com.example.vedcreationapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutUsActivity extends AppCompatActivity {

    Button rateBtn, shareBtn, instaBtn, ytBtn, emailBtn, linkedinBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);

        rateBtn = findViewById(R.id.rate_btn);
        shareBtn = findViewById(R.id.share_btn);
        instaBtn = findViewById(R.id.insta_btn);
        ytBtn = findViewById(R.id.yt_btn);
        emailBtn = findViewById(R.id.email_btn);
        linkedinBtn = findViewById(R.id.linkedin_btn);

        rateBtn.setOnClickListener(view -> {
            Uri uri = Uri.parse("market://details?id=" + getPackageName());
            Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
            try {
                startActivity(goToMarket);
            } catch (ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
            }
        });

        shareBtn.setOnClickListener(view -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this app!");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Download VedCreation now:\nhttps://play.google.com/store/apps/details?id=" + getPackageName());
            startActivity(Intent.createChooser(shareIntent, "Share Via"));
        });

        instaBtn.setOnClickListener(view -> {
            Uri uri = Uri.parse("https://instagram.com/tayadevedu_1601");
            Intent insta = new Intent(Intent.ACTION_VIEW, uri);
            insta.setPackage("com.instagram.android");
            try {
                startActivity(insta);
            } catch (ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            }
        });

        ytBtn.setOnClickListener(view -> {
            Intent ytIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/@vedanttayade2171"));
            ytIntent.setPackage("com.google.android.youtube");
            try {
                startActivity(ytIntent);
            } catch (ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/@vedanttayade2171")));
            }
        });

        emailBtn.setOnClickListener(view -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:vedutayde406@gmail.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Regarding VedCreation App");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Hi Vedant, I’d like to share some feedback...");
            try {
                startActivity(Intent.createChooser(emailIntent, "Send Email"));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No email app found.", Toast.LENGTH_SHORT).show();
            }
        });

        linkedinBtn.setOnClickListener(view -> {
            Intent linkedInIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.linkedin.com/in/vedant-tayade-a92a8b359"));
            startActivity(linkedInIntent);
        });
    }
}
