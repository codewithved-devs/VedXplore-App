package com.example.vedcreationapp;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.view.autofill.AutofillManager;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.vedcreationapp.Common.NetworkChangeReceiver;
import com.example.vedcreationapp.Common.NetworkDetails;
import com.example.vedcreationapp.Common.NoInternetActivity;
import com.google.android.material.snackbar.Snackbar;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class RegisterActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 101;

    private EditText etName, etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister, btnSelectImage;
    private CheckBox cbShowHidePassword;
    private TextView tvLogin, tvPasswordStrength; // Added password strength label
    private ImageView ivProfilePreview;

    private Uri selectedImageUri;
    SharedPreferences preferences;
    DBHelper dbHelper;

    // Network change receiver
    private NetworkChangeReceiver networkChangeReceiver = new NetworkChangeReceiver();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Internet check on launch
        if (!NetworkDetails.isConnectedToInternet(this)) {
            startActivity(new Intent(RegisterActivity.this, NoInternetActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        cbShowHidePassword = findViewById(R.id.cbShowHidePassword);
        tvLogin = findViewById(R.id.tvLogin);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        ivProfilePreview = findViewById(R.id.ivProfilePreview);

        // ✅ Added TextView in layout for password strength (id: tvPasswordStrength)
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);

        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        dbHelper = new DBHelper(this);

        // Show/Hide password toggle
        cbShowHidePassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etPassword.setTransformationMethod(null);
                etConfirmPassword.setTransformationMethod(null);
            } else {
                etPassword.setTransformationMethod(new PasswordTransformationMethod());
                etConfirmPassword.setTransformationMethod(new PasswordTransformationMethod());
            }
        });

        // ✅ Password strength meter
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                updatePasswordStrength(s.toString());
            }
        });

        // Go to Login
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        // Select profile image
        btnSelectImage.setOnClickListener(v -> openImagePicker());

        // Register user
        btnRegister.setOnClickListener(v -> registerUser());

        // ✅ Snackbar update on connectivity change
        NetworkChangeReceiver.setNetworkChangeListener(isConnected -> {
            String msg = isConnected ? "Internet Connected ✅" : "No Internet Connection ❌";
            Snackbar.make(findViewById(android.R.id.content), msg, Snackbar.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(networkChangeReceiver, new android.content.IntentFilter(android.net.ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(networkChangeReceiver);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Profile Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            ivProfilePreview.setImageURI(selectedImageUri);
        }
    }

    private byte[] convertImageToByteArray(Uri imageUri) {
        if (imageUri == null) return null;
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        // ✅ Check if user exists BEFORE inserting
        if (dbHelper.isUserExists(username, email)) {
            Toast.makeText(this, "Username or Email already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        byte[] profileImageBytes = null;
        if (selectedImageUri != null) {
            profileImageBytes = convertImageToByteArray(selectedImageUri);
        }

        boolean inserted = dbHelper.registerUser(name, username, "", email, password, profileImageBytes);
        if (inserted) {
            Toast.makeText(this, "Registration failed! Try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("userfullname", name);
        editor.putString("usernames", username);
        editor.putString("email", email);
        editor.putBoolean("isLoggedIn", true);
        if (selectedImageUri != null) editor.putString("profile_image_uri", selectedImageUri.toString());
        editor.apply();

        Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AutofillManager autofillManager = getSystemService(AutofillManager.class);
            if (autofillManager != null && autofillManager.isEnabled()) {
                autofillManager.commit();
            }
        }

        startActivity(new Intent(RegisterActivity.this, HomeActivity.class));
        finish();
    }

    // ✅ Password strength logic
    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            tvPasswordStrength.setText("");
            return;
        }

        int strength = 0;
        if (password.length() >= 6) strength++;
        if (password.matches(".*[A-Z].*")) strength++;
        if (password.matches(".*[0-9].*")) strength++;
        if (password.matches(".*[@#$%^&+=!].*")) strength++;

        if (strength <= 1) {
            tvPasswordStrength.setText("Weak Password");
            tvPasswordStrength.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else if (strength == 2) {
            tvPasswordStrength.setText("Medium Password");
            tvPasswordStrength.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        } else {
            tvPasswordStrength.setText("Strong Password");
            tvPasswordStrength.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }
    }
}
