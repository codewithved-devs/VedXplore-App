package com.example.vedcreationapp.Common;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class NetworkChangeReceiver extends BroadcastReceiver {

    public interface NetworkChangeListener {
        void onNetworkChange(boolean isConnected);
    }

    private static NetworkChangeListener listener;

    public static void setNetworkChangeListener(NetworkChangeListener networkChangeListener) {
        listener = networkChangeListener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        boolean isConnected = NetworkDetails.isConnectedToInternet(context);

        // Default toast
        String message = isConnected ? "Internet Connected ✅" : "No Internet Connection ❌";
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();

        // Callback for other designs
        if (listener != null) {
            listener.onNetworkChange(isConnected);
        }
    }
}