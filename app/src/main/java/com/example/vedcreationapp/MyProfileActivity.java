package com.example.vedcreationapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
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

public class MyProfileActivity extends AppCompatActivity {

    public static final int PICK_IMAGE_REQUEST = 999;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    TextView tvFullName, tvUserName, tvMobileNo, tvEmail, tvToken;
    ImageView ivMyProfilePhoto;
    Button btnEdit, btnChangePhoto, btnDeleteAccount;
    DBHelper dbHelper;

    String loggedInUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        editor = preferences.edit();
        dbHelper = new DBHelper(this);

        tvFullName = findViewById(R.id.tvFullNameMyProfile);
        tvUserName = findViewById(R.id.tvUsernameMyProfile);
        tvMobileNo = findViewById(R.id.tvMyProfileMobileNo);
        tvEmail = findViewById(R.id.tvEmailMyProfile);
        tvToken = findViewById(R.id.tvMyProfileToken);
        ivMyProfilePhoto = findViewById(R.id.ivMySelectedProfile);
        btnEdit = findViewById(R.id.btnEditMyProfile);
        btnChangePhoto = findViewById(R.id.btnChangePhotoMyProfile);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccountMyProfile);

        loggedInUsername = preferences.getString("usernames", preferences.getString("loggedInUser", ""));
        loadUserFromDB();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(MyProfileActivity.this, EditMyProfileActivity.class);
            intent.putExtra("userIdentifier", loggedInUsername);
            startActivity(intent);
        });

        btnChangePhoto.setOnClickListener(v -> chooseImage());

        btnDeleteAccount.setOnClickListener(v -> {
            if (!loggedInUsername.isEmpty()) {
                if (dbHelper.deleteUser(loggedInUsername)) {
                    editor.clear().apply();
                    Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, RegisterActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadUserFromDB() {
        try (Cursor cursor = dbHelper.getUniqueUser(loggedInUsername)) {
            if (cursor != null && cursor.moveToFirst()) {
                tvFullName.setText("My Full Name :- " + cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_FULLNAME)));
                tvUserName.setText("My User Name :- " + cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_USERNAME)));
                tvMobileNo.setText("My Mobile No. :- " + cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_MOBILE)));
                tvEmail.setText("My Email :- " + cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EMAIL)));
                tvToken.setText(preferences.getString("token", ""));

                byte[] image = cursor.getBlob(cursor.getColumnIndexOrThrow(DBHelper.COL_PROFILE_IMAGE));
                if (image != null && image.length > 0) {
                    Glide.with(this).load(image).circleCrop().into(ivMyProfilePhoto);
                    return;
                }
            }

            // fallback to prefs uri
            String imageUriString = preferences.getString("profile_image_uri", null);
            if (imageUriString != null) {
                Glide.with(this).load(Uri.parse(imageUriString)).circleCrop().into(ivMyProfilePhoto);
            }
        }
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Profile Photo"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            Glide.with(this).load(uri).circleCrop().into(ivMyProfilePhoto);

            // save fallback URI to prefs
            editor.putString("profile_image_uri", uri.toString());
            editor.apply();

            // convert to bytes & save to DB (profile_image blob)
            try {
                Bitmap bitmap;
                if (Build.VERSION.SDK_INT < 28) {
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                } else {
                    ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), uri);
                    bitmap = ImageDecoder.decodeBitmap(source);
                }
                byte[] bytes = getBytes(bitmap);
                if (!loggedInUsername.isEmpty()) {
                    // update only profile image (pass same values for other fields from prefs)
                    dbHelper.updateUser(loggedInUsername,
                            preferences.getString("userfullname", ""),
                            loggedInUsername,
                            preferences.getString("mobileno", ""),
                            preferences.getString("email", ""),
                            preferences.getString("password", ""),
                            bytes);
                }
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to read selected image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private byte[] getBytes(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserFromDB();
    }
}
