package com.example.vedcreationapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.method.PasswordTransformationMethod;
import android.util.Base64;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;


public class LoginActivity extends AppCompatActivity {

    ImageView ivLoginLogo;
    EditText etLoginUsername, etLoginPassword;
    CheckBox cbLoginShowHidePassword;
    Button btnLoginLogin;
    TextView tvLoginNewUser;
    SignInButton btnGoogleSignIn;

    SharedPreferences preferences;
    DBHelper dbHelper;

    private static final int RC_SIGN_IN = 100;
    private GoogleSignInClient mGoogleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        dbHelper = new DBHelper(this);

        // Auto-login if already logged in
        if (preferences.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        ivLoginLogo = findViewById(R.id.ivLoginLogo);
        etLoginUsername = findViewById(R.id.etLoginUsername);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        cbLoginShowHidePassword = findViewById(R.id.cbLoginShowHidePassword);
        btnLoginLogin = findViewById(R.id.btLoginLogin);
        tvLoginNewUser = findViewById(R.id.tvLoginNewUser);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);

        // Toggle password visibility
        cbLoginShowHidePassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) etLoginPassword.setTransformationMethod(null);
            else etLoginPassword.setTransformationMethod(new PasswordTransformationMethod());
        });

        // New user link
        tvLoginNewUser.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        // Normal Login
        btnLoginLogin.setOnClickListener(v -> handleNormalLogin());

        // Google Sign-In setup
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        btnGoogleSignIn.setOnClickListener(v -> signInWithGoogle());
    }

    private void handleNormalLogin() {
        String userIdentifier = etLoginUsername.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (userIdentifier.isEmpty()) {
            etLoginUsername.setError("Username / Mobile / Email is required");
            return;
        }
        if (password.isEmpty()) {
            etLoginPassword.setError("Password is required");
            return;
        }

        boolean ok = dbHelper.loginUser(userIdentifier, password);
        if (!ok) {
            Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            return;
        }

        try (Cursor cursor = dbHelper.getUniqueUser(userIdentifier)) {
            if (cursor != null && cursor.moveToFirst()) {
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_FULLNAME));
                String username = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_USERNAME));
                String mobile = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_MOBILE));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EMAIL));
                byte[] imageBytes = cursor.getBlob(cursor.getColumnIndexOrThrow(DBHelper.COL_PROFILE_IMAGE));

                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("loginType", "normal");
                editor.putString("loggedInUser", userIdentifier);
                editor.putString("userfullname", fullName);
                editor.putString("usernames", username);
                editor.putString("mobileno", mobile);
                editor.putString("email", email);

                if (imageBytes != null && imageBytes.length > 0) {
                    String imageKey = Base64.encodeToString(imageBytes, Base64.DEFAULT);
                    editor.putString("profileImageBase64", imageKey);
                }
                editor.apply();
            }
        }

        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
        finish();
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleGoogleSignInResult(task);
        }
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            if (account != null) {
                String name = account.getDisplayName();
                String email = account.getEmail();
                String photoUrl = account.getPhotoUrl() != null ? account.getPhotoUrl().toString() : "";

                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("loginType", "google");
                editor.putString("userfullname", name);
                editor.putString("email", email);
                editor.putString("photoUrl", photoUrl);
                editor.apply();

                startActivity(new Intent(this, HomeActivity.class));
                finish();

                Toast.makeText(this, "Welcome " + name, Toast.LENGTH_SHORT).show();
            }
        } catch (ApiException e) {
            Toast.makeText(this, "Google Sign-In Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
