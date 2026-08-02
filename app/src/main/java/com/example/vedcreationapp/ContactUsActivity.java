package com.example.vedcreationapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;

public class ContactUsActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 101;

    private VideoView videoViewHeader;
    private TextView tvEmail, tvPhone, tvLocation;
    private EditText etPhone, etMessage, etRecipientEmail, etSubject, etEmailMessage;
    private Button btnSendMessage, btnSendEmail;
    private MaterialCardView cardEmail, cardPhone, cardLocation;

    private String pendingPhone, pendingMessage; // store when asking permission

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us); // <-- your XML filename

        // 🎥 Video View Setup
        videoViewHeader = findViewById(R.id.videoViewHeader);
        String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.vedxplore_intro;
        videoViewHeader.setVideoURI(Uri.parse(videoPath));
        videoViewHeader.start();
        videoViewHeader.setOnPreparedListener(mp -> mp.setLooping(true));

        // 🔗 Initialize Views
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvLocation = findViewById(R.id.tvLocation);

        etPhone = findViewById(R.id.etPhone);
        etMessage = findViewById(R.id.etMessage);
        etRecipientEmail = findViewById(R.id.etRecipientEmail);
        etSubject = findViewById(R.id.etSubject);
        etEmailMessage = findViewById(R.id.etEmailMessage);

        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnSendEmail = findViewById(R.id.btnSendEmail);

        cardEmail = findViewById(R.id.cardEmail);
        cardPhone = findViewById(R.id.cardPhone);
        cardLocation = findViewById(R.id.cardLocation);

        // 📧 Email Card Click
        cardEmail.setOnClickListener(v -> {
            String email = tvEmail.getText().toString();
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null));
            startActivity(Intent.createChooser(intent, "Send Email"));
        });

        // 📞 Phone Card Click
        cardPhone.setOnClickListener(v -> {
            String phone = tvPhone.getText().toString();
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
            startActivity(intent);
        });

        // 📍 Location Card Click
        cardLocation.setOnClickListener(v -> {
            String location = tvLocation.getText().toString();
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(location));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        });

        // 📱 Send SMS (Message Form)
        btnSendMessage.setOnClickListener(v -> {
            pendingPhone = etPhone.getText().toString().trim();
            pendingMessage = etMessage.getText().toString().trim();

            if (pendingPhone.isEmpty() || pendingMessage.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check SMS permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
            } else {
                sendSMS(pendingPhone, pendingMessage);
            }
        });

        // 📧 Send Email Form
        btnSendEmail.setOnClickListener(v -> {
            String recipient = etRecipientEmail.getText().toString().trim();
            String subject = etSubject.getText().toString().trim();
            String message = etEmailMessage.getText().toString().trim();

            if (recipient.isEmpty() || subject.isEmpty() || message.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + recipient));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                emailIntent.putExtra(Intent.EXTRA_TEXT, message);

                try {
                    startActivity(Intent.createChooser(emailIntent, "Send Email"));
                } catch (Exception e) {
                    Toast.makeText(this, "No Email app found", Toast.LENGTH_SHORT).show();
                }

                etRecipientEmail.setText("");
                etSubject.setText("");
                etEmailMessage.setText("");
            }
        });
    }

    // 📩 Actual SMS Sending
    private void sendSMS(String phone, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phone, null, message, null, null);
            Toast.makeText(this, "Message Sent Successfully!", Toast.LENGTH_SHORT).show();
            etPhone.setText("");
            etMessage.setText("");
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // 🛡️ Handle Permission Result
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSMS(pendingPhone, pendingMessage);
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
