package com.example.vedcreationapp;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

public class SplashActivity extends AppCompatActivity {

    //Classname objectname;
    LinearLayout llMain;
    ImageView ivMainLogo;
    TextView tvMainTitle, tvMainSlogan;

    SharedPreferences preferences; //store temp data //react asb database
    SharedPreferences.Editor editor; //put or edit data

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        editor = preferences.edit();

        //objectname = findViewById(R.id.idname);
        llMain = findViewById(R.id.llmain);
        ivMainLogo = findViewById(R.id.ivmainlogo);
        tvMainTitle = findViewById(R.id.tvmaintitle);
        tvMainSlogan = findViewById(R.id.tvmainslogan);

        // Load animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);

        // Apply animation
        ivMainLogo.startAnimation(fadeIn);
        tvMainTitle.startAnimation(fadeIn);
        tvMainSlogan.startAnimation(fadeIn);

        // Move to next screen after delay
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, 3000);

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                            return;
                        }

                        // Get new FCM registration token
                        String token = task.getResult();


                        Toast.makeText(SplashActivity.this, token, Toast.LENGTH_SHORT).show();

                        editor.putString("token",token).commit();
                    }
                });
    }

}
