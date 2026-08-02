package com.example.vedcreationapp;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class EditMyProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 101;

    EditText etFullName, etUserName, etMobileNo, etEmail, etPassword;
    ImageView ivEditProfileImage;
    Button btnUpdateChanges, btnDeleteUser;
    TextView tvTapToChange, tvGoBack;

    DBHelper dbHelper;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    String userIdentifier;
    String originalUsername;
    byte[] selectedImageBytes = null;
    Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_my_profile);

        etFullName = findViewById(R.id.etEditFullName);
        etUserName = findViewById(R.id.etEditUserName);
        etMobileNo = findViewById(R.id.etEditMobileNo);
        etEmail = findViewById(R.id.etEditEmail);
        etPassword = findViewById(R.id.etEditPassword);
        ivEditProfileImage = findViewById(R.id.ivEditProfileImage);
        btnUpdateChanges = findViewById(R.id.btnUpdateChanges);
        btnDeleteUser = findViewById(R.id.btnDeleteUser);
        tvTapToChange = findViewById(R.id.tvTapToChange);
        tvGoBack = findViewById(R.id.tvGoBack);

        dbHelper = new DBHelper(this);
        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        editor = preferences.edit();

        userIdentifier = getIntent().getStringExtra("userIdentifier");
        if (userIdentifier == null) userIdentifier = preferences.getString("usernames", "");

        loadUserData(userIdentifier);

        ivEditProfileImage.setOnClickListener(v -> openImagePicker());
        tvTapToChange.setOnClickListener(v -> openImagePicker());

        btnUpdateChanges.setOnClickListener(v -> doUpdate());

        btnDeleteUser.setOnClickListener(v -> {
            if (originalUsername != null && !originalUsername.isEmpty()) {
                boolean deleted = dbHelper.deleteUser(originalUsername);
                if (deleted) {
                    editor.clear().apply();
                    Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, RegisterActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvGoBack.setOnClickListener(v -> finish());
    }

    private void loadUserData(String identifier) {
        try (android.database.Cursor cursor = dbHelper.getUniqueUser(identifier)) {
            if (cursor != null && cursor.moveToFirst()) {
                originalUsername = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_USERNAME));
                etFullName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_FULLNAME)));
                etUserName.setText(originalUsername);
                etMobileNo.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_MOBILE)));
                etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EMAIL)));
                etPassword.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_PASSWORD)));

                byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DBHelper.COL_PROFILE_IMAGE));
                if (imageBytes != null && imageBytes.length > 0) {
                    Glide.with(this).load(imageBytes).circleCrop().into(ivEditProfileImage);
                } else {
                    String uri = preferences.getString("profile_image_uri", null);
                    if (uri != null) Glide.with(this).load(Uri.parse(uri)).circleCrop().into(ivEditProfileImage);
                }
            } else {
                // fallback to prefs
                etFullName.setText(preferences.getString("userfullname", ""));
                etUserName.setText(preferences.getString("usernames", ""));
                etMobileNo.setText(preferences.getString("mobileno", ""));
                etEmail.setText(preferences.getString("email", ""));
            }
        }
    }

    private void openImagePicker() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryIntent.setType("image/*");
        startActivityForResult(Intent.createChooser(galleryIntent, "Select Profile Image"), PICK_IMAGE_REQUEST);
    }

    private void doUpdate() {
        String newFullName = etFullName.getText().toString().trim();
        String newUsername = etUserName.getText().toString().trim();
        String newMobile = etMobileNo.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();

        boolean updated = dbHelper.updateUser(originalUsername, newFullName, newUsername, newMobile, newEmail, newPassword, selectedImageBytes);
        if (updated) {
            editor.putString("userfullname", newFullName);
            editor.putString("usernames", newUsername);
            editor.putString("mobileno", newMobile);
            editor.putString("email", newEmail);
            if (selectedImageUri != null) editor.putString("profile_image_uri", selectedImageUri.toString());
            editor.apply();

            Toast.makeText(this, "Changes Updated", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(EditMyProfileActivity.this, MyProfileActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Update Failed. Username/Mobile/Email may already exist.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            Glide.with(this).load(selectedImageUri).circleCrop().into(ivEditProfileImage);
            editor.putString("profile_image_uri", selectedImageUri.toString()).apply();

            // convert to bytes
            try {
                Bitmap bitmap;
                if (Build.VERSION.SDK_INT < 28) {
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                } else {
                    ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), selectedImageUri);
                    bitmap = ImageDecoder.decodeBitmap(source);
                }
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                selectedImageBytes = stream.toByteArray();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to read selected image", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
