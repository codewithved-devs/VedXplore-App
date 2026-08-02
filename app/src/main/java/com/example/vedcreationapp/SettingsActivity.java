package com.example.vedcreationapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    LinearLayout notifications, language, feedback, terms, privacy, help, version, logout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize views
        notifications = findViewById(R.id.notifications_text);
        language = findViewById(R.id.language_text);
        feedback = findViewById(R.id.feedback_text);
        terms = findViewById(R.id.terms_text);

        // Add new views
        privacy = findViewById(R.id.privacy_text);
        help = findViewById(R.id.help_text);
        version = findViewById(R.id.version_text);
        logout = findViewById(R.id.logout_text);

        // 🔔 Notifications
        notifications.setOnClickListener(v -> {
            startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
        });

        // 🌐 Language
        language.setOnClickListener(v -> {
            Toast.makeText(this, "Language selection coming soon!", Toast.LENGTH_SHORT).show();
        });

        // 📤 Feedback
        feedback.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:"));
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"support@vedxplore.com"});
            intent.putExtra(Intent.EXTRA_SUBJECT, "Feedback for VedCreation App");
            intent.putExtra(Intent.EXTRA_TEXT, "Write your feedback here...");
            try {
                startActivity(Intent.createChooser(intent, "Send Email"));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });

        // 📄 Terms
        terms.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://yourdomain.com/terms"));
            startActivity(browserIntent);
        });

        // 🛡 Privacy Policy
        privacy.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://yourdomain.com/privacy"));
            startActivity(browserIntent);
        });

        // ❓ Help Center
        help.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://yourdomain.com/help"));
            startActivity(intent);
        });

        // 📱 App Version
        version.setOnClickListener(v -> {
            Toast.makeText(this, "Version 1.0.0", Toast.LENGTH_SHORT).show();
        });

        // 🔓 Logout
        logout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
            // Add logout logic if using Firebase/AuthManager etc.
            // startActivity(new Intent(this, LoginActivity.class));
            // finish();
        });
    }
}
