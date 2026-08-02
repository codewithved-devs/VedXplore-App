package com.example.vedcreationapp;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Switch;
import android.widget.Toast;
import android.net.ConnectivityManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.vedcreationapp.Common.NetworkChangeReceiver;
import com.example.vedcreationapp.Common.NetworkDetails;
import com.example.vedcreationapp.Common.NoInternetActivity;
import com.example.vedcreationapp.Fragment.BookingsFragment;
import com.example.vedcreationapp.Fragment.EntertainmentFragment;
import com.example.vedcreationapp.Fragment.ExploreFragment;
import com.example.vedcreationapp.Fragment.HomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

public class HomeActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    private HomeFragment homeFragment = new HomeFragment();
    private ExploreFragment exploreFragment = new ExploreFragment();
    private BookingsFragment bookingsFragment = new BookingsFragment();
    private EntertainmentFragment entertainmentFragment = new EntertainmentFragment();

    private BottomNavigationView bottomNavigationView;
    private boolean doubleBackToExit = false;

    // Network change receiver
    private final NetworkChangeReceiver networkChangeReceiver = new NetworkChangeReceiver();

    // Theme manager
    private ThemePreferenceManager themePreferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themePreferenceManager = new ThemePreferenceManager(this);

        // ✅ Apply theme before loading layout
        if (themePreferenceManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);

        // 🔐 Check login state
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        boolean isLoggedIn = preferences.getBoolean("isLoggedIn", false);

        if (!isLoggedIn) {
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // ✅ Check internet on launch
        if (!NetworkDetails.isConnectedToInternet(this)) {
            startActivity(new Intent(HomeActivity.this, NoInternetActivity.class));
            finish();
            return;
        }

        // ✅ Load UI
        setContentView(R.layout.activity_home);

        bottomNavigationView = findViewById(R.id.homeBottomNavView);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);

        // Default tab
        bottomNavigationView.setSelectedItemId(R.id.homeBottomNavHome);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.homeFrameLayout, homeFragment)
                .commit();

        // Snackbar update on connectivity change
        NetworkChangeReceiver.setNetworkChangeListener(isConnected -> {
            String msg = isConnected ? "Internet Connected ✅" : "No Internet Connection ❌";
            Snackbar.make(findViewById(android.R.id.content), msg, Snackbar.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(networkChangeReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(networkChangeReceiver);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.homeBottomNavHome) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.homeFrameLayout, homeFragment)
                    .commit();
            return true;
        } else if (itemId == R.id.homeBottomNavExplore) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.homeFrameLayout, exploreFragment)
                    .commit();
            return true;
        } else if (itemId == R.id.homeBottomNavBookings) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.homeFrameLayout, bookingsFragment)
                    .commit();
            return true;
        } else if (itemId == R.id.homeBottomNavEntertainment) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.homeFrameLayout, entertainmentFragment)
                    .commit();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExit) {
            super.onBackPressed();
            return;
        }

        doubleBackToExit = true;
        Toast.makeText(this, "Press again to exit", Toast.LENGTH_SHORT).show();

        new Handler().postDelayed(() -> doubleBackToExit = false, 2000);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.home_menu, menu);

        // 🌙 Theme switch setup
        MenuItem themeItem = menu.findItem(R.id.action_theme_switch);
        if (themeItem != null && themeItem.getActionView() != null) {
            Switch themeSwitch = themeItem.getActionView().findViewById(R.id.action_switch);

            // Set current state
            themeSwitch.setChecked(themePreferenceManager.isDarkMode());

            // Toggle listener
            themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked == themePreferenceManager.isDarkMode()) {
                    // ⚡ Avoid duplicate toggle
                    return;
                }

                themePreferenceManager.setDarkMode(isChecked);

                View rootView = getWindow().getDecorView().findViewById(android.R.id.content);
                Animation fadeOut = AnimationUtils.loadAnimation(this, R.anim.theme_fade_out);

                fadeOut.setAnimationListener(new Animation.AnimationListener() {
                    @Override
                    public void onAnimationStart(Animation animation) {}

                    @Override
                    public void onAnimationEnd(Animation animation) {
                        if (isChecked) {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                        } else {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                        }

                        // ✅ Recreate activity after theme mode applied
                        recreate();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    }

                    @Override
                    public void onAnimationRepeat(Animation animation) {}
                });

                rootView.startAnimation(fadeOut);
            });
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menuLogout) {
            showLogoutDialog();
            return true;
        } else if (id == R.id.menuMyLocation) {
            startActivity(new Intent(this, MyLocationActivity.class));
            return true;
        } else if (id == R.id.menuAboutUs) {
            startActivity(new Intent(this, AboutUsActivity.class));
            return true;
        } else if (id == R.id.menuContactUs) {
            startActivity(new Intent(this, ContactUsActivity.class));
            return true;
        } else if (id == R.id.menuSettings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.menuMyProfile) {
            startActivity(new Intent(this, MyProfileActivity.class));
            return true;
        } else if (id == R.id.menuEditProfile) {
            startActivity(new Intent(this, EditMyProfileActivity.class));
            return true;
        } else if (id == R.id.menuQRCode) {
            startActivity(new Intent(this, QRImageActivity.class));
            return true;
        } else if (id == R.id.menuQRScanner) {
            startActivity(new Intent(this, QRScannerActivity.class));
            return true;
        } else {
            Toast.makeText(this, item.getTitle() + " clicked", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Do you want to logout?")
                .setPositiveButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setNegativeButton("Logout", (dialog, which) -> {
                    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(HomeActivity.this);
                    prefs.edit().putBoolean("isLoggedIn", false).apply();

                    Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setCancelable(false)
                .create()
                .show();
    }
}
