package com.example.vedcreationapp;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import com.journeyapps.barcodescanner.CaptureManager;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.journeyapps.barcodescanner.camera.CameraSettings;

public class QRScannerActivity extends Activity {
    private DecoratedBarcodeView barcodeView;
    private CaptureManager capture;
    private boolean isFlashOn = false;
    private int currentCameraId = 0;

    private ImageButton flashButton, switchCameraButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        barcodeView = findViewById(R.id.decoratedBarcodeView);
        flashButton = findViewById(R.id.flashlightBtn);
        switchCameraButton = findViewById(R.id.switchCameraBtn);

        // Initial Camera Settings
        applyCameraSettings(currentCameraId);

        // Capture Manager setup
        capture = new CaptureManager(this, barcodeView);
        capture.initializeFromIntent(getIntent(), savedInstanceState);
        capture.decode();

        // Flashlight toggle
        flashButton.setOnClickListener(v -> {
            if (isFlashOn) {
                barcodeView.setTorchOff();
                isFlashOn = false;
                flashButton.setImageResource(R.drawable.ic_flash_off);
            } else {
                barcodeView.setTorchOn();
                isFlashOn = true;
                flashButton.setImageResource(R.drawable.ic_flash_on);
            }
        });

        // Switch camera
        switchCameraButton.setOnClickListener(v -> {
            currentCameraId = (currentCameraId == 0) ? 1 : 0;
            restartCameraWithNewSettings();
        });

        // Callback for scan result
        barcodeView.decodeContinuous(result -> {
            if (result != null) {
                barcodeView.pause(); // pause scanning
                playScanFeedback();
                Toast.makeText(this, "Scanned: " + result.getText(), Toast.LENGTH_LONG).show();

                // Return result (if needed)
                Intent intent = new Intent();
                intent.putExtra("SCAN_RESULT", result.getText());
                setResult(Activity.RESULT_OK, intent);
                finish();
            }
        });
    }

    private void applyCameraSettings(int cameraId) {
        CameraSettings settings = new CameraSettings();
        settings.setRequestedCameraId(cameraId);
        barcodeView.getBarcodeView().setCameraSettings(settings);
    }

    private void restartCameraWithNewSettings() {
        barcodeView.pause();
        applyCameraSettings(currentCameraId);
        barcodeView.resume();
    }

    private void playScanFeedback() {
        MediaPlayer player = MediaPlayer.create(this, R.raw.beep); // place scan_sound.mp3 in res/raw
        player.start();

        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) vibrator.vibrate(300);
    }

    @Override
    protected void onResume() {
        super.onResume();
        capture.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        capture.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        capture.onDestroy();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        capture.onDestroy();
    }
}
