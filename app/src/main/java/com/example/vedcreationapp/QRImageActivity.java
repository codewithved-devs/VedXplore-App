package com.example.vedcreationapp;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;
import com.example.vedcreationapp.BitmapLuminanceSource;

import java.io.OutputStream;

public class QRImageActivity extends AppCompatActivity {

    private ImageView qrImageView;
    private Button switchModeBtn, goToScannerBtn, saveImageBtn, scanFromGalleryBtn;
    private boolean isShowingQR = true;

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                            scanImage(bitmap);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_image);

        qrImageView = findViewById(R.id.qrImageView);
        switchModeBtn = findViewById(R.id.switchModeBtn);
        goToScannerBtn = findViewById(R.id.goToScannerBtn);
        saveImageBtn = findViewById(R.id.saveImageBtn);
        scanFromGalleryBtn = findViewById(R.id.scanFromGalleryBtn);

        qrImageView.setImageResource(R.drawable.sample_qr);
        switchModeBtn.setText("Switch to Barcode");

        switchModeBtn.setOnClickListener(v -> {
            isShowingQR = !isShowingQR;
            switchModeBtn.setText(isShowingQR ? "Switch to Barcode" : "Switch to QR Code");

            qrImageView.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                qrImageView.setImageResource(isShowingQR ? R.drawable.sample_qr : R.drawable.sample_barcode);
                qrImageView.animate().alpha(1f).setDuration(150).start();
            }).start();
        });

        goToScannerBtn.setOnClickListener(v -> {
            startActivity(new Intent(QRImageActivity.this, QRScannerActivity.class));
        });

        saveImageBtn.setOnClickListener(v -> saveCurrentImage());

        scanFromGalleryBtn.setOnClickListener(v -> openGallery());
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void scanImage(Bitmap bitmap) {
        try {
            int width = bitmap.getWidth(), height = bitmap.getHeight();
            int[] pixels = new int[width * height];
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

            BinaryBitmap binaryBitmap = new BinaryBitmap(
                    new HybridBinarizer(new BitmapLuminanceSource(bitmap))
            );

            MultiFormatReader reader = new MultiFormatReader();
            Result result = reader.decode(binaryBitmap);
            Toast.makeText(this, "Scanned VedXplore Developed by: Vedant Tayade !!!" , Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "No QR/Barcode detected", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveCurrentImage() {
        Bitmap bitmap = ((BitmapDrawable) qrImageView.getDrawable()).getBitmap();
        if (bitmap == null) {
            Toast.makeText(this, "No image to save", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveImageAndroidQ(bitmap);
        } else {
            Toast.makeText(this, "Saving supported only on Android 10+", Toast.LENGTH_SHORT).show();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void saveImageAndroidQ(Bitmap bitmap) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "vedcode_" + System.currentTimeMillis() + ".png");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/VedCreationApp");

        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        try {
            if (uri != null) {
                OutputStream outputStream = getContentResolver().openOutputStream(uri);
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
                if (outputStream != null) outputStream.close();
                Toast.makeText(this, "Image saved to gallery", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
        }
    }
}
