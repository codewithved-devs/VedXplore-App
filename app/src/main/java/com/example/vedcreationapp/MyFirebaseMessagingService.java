package com.example.vedcreationapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // Step 1: Notification click -> open MyProfileActivity
        Intent intent = new Intent(this, MyProfileActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        // Step 2: Create notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "VedXploreChannel")
                .setSmallIcon(R.drawable.ved_xplore)
                .setContentTitle("VedXplore")
                .setContentText("New Places Just Dropped!")
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        // Step 3: Create channel (for Android 8+)
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "VedXploreChannel", "VedXplore Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(channel);
        }

        // Step 4: Show notification
        manager.notify(0, builder.build());
    }

}