package com.example.vedcreationapp.Fragment;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.vedcreationapp.Common.Internet_Change_Listener;
import com.example.vedcreationapp.R;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BookingsFragment extends Fragment {

    ImageView ivBookingImage;
    Button btnBookingCaptureImage, btnBookingPickImage, btnBookingCopy, btnBookingShare, btnBookingSave;
    TextView tvBookingDisplayText;

    private File photoFile;
    private Uri photoUri;

    private final Internet_Change_Listener internetChangeListener = new Internet_Change_Listener();
    private final TextRecognizer recognizer =
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

    public BookingsFragment() {
    }

    // Permission launcher for Camera
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(getActivity(), "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    // Camera launcher
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    if (photoFile != null && photoFile.exists()) {
                        Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                        ivBookingImage.setImageBitmap(bitmap);
                        runTextRecognition(bitmap);
                    }
                }
            });

    // Gallery launcher
    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                                requireContext().getContentResolver(), selectedImageUri);
                        ivBookingImage.setImageBitmap(bitmap);
                        runTextRecognition(bitmap);
                    } catch (IOException e) {
                        Toast.makeText(getActivity(), "Error loading image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);

        ivBookingImage = view.findViewById(R.id.ivBookingImage);
        btnBookingCaptureImage = view.findViewById(R.id.btnBookingCaptureImage);
        btnBookingPickImage = view.findViewById(R.id.btnBookingPickImage);
        tvBookingDisplayText = view.findViewById(R.id.tvBookingDisplayText);
        btnBookingCopy = view.findViewById(R.id.btnBookingCopy);
        btnBookingShare = view.findViewById(R.id.btnBookingShare);
        btnBookingSave = view.findViewById(R.id.btnBookingSave);

        Toast.makeText(getActivity(), "Bookings Fragment Opened", Toast.LENGTH_SHORT).show();

        // Capture button
        btnBookingCaptureImage.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        // Gallery button
        btnBookingPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        // Copy text button
        btnBookingCopy.setOnClickListener(v -> {
            String text = tvBookingDisplayText.getText().toString();
            if (text.isEmpty() || text.equals("No text found")) {
                Toast.makeText(getActivity(), "No text to copy", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("ExtractedText", text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getActivity(), "Text copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        // Share text button
        btnBookingShare.setOnClickListener(v -> {
            String text = tvBookingDisplayText.getText().toString();
            if (text.isEmpty() || text.equals("No text found")) {
                Toast.makeText(getActivity(), "No text to share", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(shareIntent, "Share text via"));
        });

        // Save text button
        btnBookingSave.setOnClickListener(v -> {
            String text = tvBookingDisplayText.getText().toString();
            if (text.isEmpty() || text.equals("No text found")) {
                Toast.makeText(getActivity(), "No text to save", Toast.LENGTH_SHORT).show();
                return;
            }
            saveTextToFile(text);
        });

        return view;
    }

    private void openCamera() {
        try {
            photoFile = createImageFile();
            photoUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", photoFile);

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            cameraLauncher.launch(intent);

        } catch (IOException e) {
            Toast.makeText(getActivity(), "Error creating file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireContext().getExternalFilesDir(null);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void runTextRecognition(Bitmap bitmap) {
        Bitmap processed = preprocessImage(bitmap);
        InputImage image = InputImage.fromBitmap(processed, 0);

        recognizer.process(image)
                .addOnSuccessListener(this::processTextRecognitionResult)
                .addOnFailureListener(e ->
                        Toast.makeText(getActivity(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private Bitmap preprocessImage(Bitmap original) {
        Bitmap grayscale = Bitmap.createBitmap(original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(grayscale);
        Paint paint = new Paint();
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0);

        float contrast = 1.5f;
        float translate = (-0.5f * contrast + 0.5f) * 255f;
        ColorMatrix contrastMatrix = new ColorMatrix(new float[]{
                contrast, 0, 0, 0, translate,
                0, contrast, 0, 0, translate,
                0, 0, contrast, 0, translate,
                0, 0, 0, 1, 0
        });
        cm.postConcat(contrastMatrix);

        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(original, 0, 0, paint);

        return grayscale;
    }

    private void processTextRecognitionResult(Text text) {
        StringBuilder stringBuilder = new StringBuilder();
        for (Text.TextBlock block : text.getTextBlocks()) {
            stringBuilder.append(block.getText()).append("\n");
        }
        if (stringBuilder.length() == 0) {
            tvBookingDisplayText.setText("No text found");
        } else {
            tvBookingDisplayText.setText(stringBuilder.toString());
        }
    }

    private void saveTextToFile(String text) {
        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            String fileName = "ExtractedText_" + System.currentTimeMillis() + ".txt";
            File file = new File(downloadsDir, fileName);

            FileOutputStream fos = new FileOutputStream(file);
            fos.write(text.getBytes());
            fos.close();

            Toast.makeText(getActivity(), "Saved in Downloads: " + fileName, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(getActivity(), "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getContext() != null) {
            IntentFilter intentFilter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
            getContext().registerReceiver(internetChangeListener, intentFilter);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (getContext() != null) {
            try {
                getContext().unregisterReceiver(internetChangeListener);
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        recognizer.close();
    }
}
