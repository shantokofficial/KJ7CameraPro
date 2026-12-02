package com.shantokofficial.kj7camerapro;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.view.CameraController;
import androidx.camera.view.LifecycleCameraController;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends ComponentActivity {
    private PreviewView previewView;
    private LifecycleCameraController cameraController;
    private boolean frontCamera = false;
    private int flashMode = ImageCapture.FLASH_MODE_OFF;
    private Button flashButton;
    private TextView statusText;

    private final ActivityResultLauncher<String> cameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) startCamera();
                else Toast.makeText(this, "Camera permission is required", Toast.LENGTH_LONG).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF000000);

        previewView = new PreviewView(this);
        previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        root.addView(previewView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        statusText = new TextView(this);
        statusText.setText("KJ7 CAMERA PRO  •  PHOTO");
        statusText.setTextColor(0xFFFFFFFF);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(8, 12, 8, 12);
        root.addView(statusText);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(8, 12, 8, 24);

        Button switchButton = new Button(this);
        switchButton.setText("Flip");
        switchButton.setOnClickListener(v -> switchCamera());
        controls.addView(switchButton);

        Button captureButton = new Button(this);
        captureButton.setText("●");
        captureButton.setTextSize(24);
        captureButton.setOnClickListener(v -> capturePhoto());
        controls.addView(captureButton);

        flashButton = new Button(this);
        flashButton.setText("Flash: Off");
        flashButton.setOnClickListener(v -> cycleFlash());
        controls.addView(flashButton);

        root.addView(controls);
        setContentView(root);
    }

    private void startCamera() {
        try {
            cameraController = new LifecycleCameraController(this);
            cameraController.setEnabledUseCases(CameraController.IMAGE_CAPTURE);
            cameraController.setCameraSelector(CameraSelector.DEFAULT_BACK_CAMERA);
            cameraController.bindToLifecycle(this);
            previewView.setController(cameraController);
            statusText.setText("KJ7 CAMERA PRO  •  READY");
        } catch (Exception e) {
            statusText.setText("Camera unavailable: " + e.getMessage());
        }
    }

    private void switchCamera() {
        if (cameraController == null) return;
        frontCamera = !frontCamera;
        try {
            cameraController.setCameraSelector(frontCamera
                    ? CameraSelector.DEFAULT_FRONT_CAMERA
                    : CameraSelector.DEFAULT_BACK_CAMERA);
        } catch (IllegalArgumentException e) {
            frontCamera = !frontCamera;
            Toast.makeText(this, "This camera is not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void cycleFlash() {
        if (cameraController == null) return;
        flashMode = (flashMode + 1) % 3;
        cameraController.setImageCaptureFlashMode(flashMode);
        String label = flashMode == ImageCapture.FLASH_MODE_OFF ? "Off"
                : flashMode == ImageCapture.FLASH_MODE_AUTO ? "Auto" : "On";
        flashButton.setText("Flash: " + label);
    }

    private void capturePhoto() {
        if (cameraController == null) return;
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, "KJ7_" + stamp + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/KJ7CameraPro");

        ImageCapture.OutputFileOptions options = new ImageCapture.OutputFileOptions.Builder(
                getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values).build();
        cameraController.takePicture(options, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(ImageCapture.OutputFileResults result) {
                        Uri uri = result.getSavedUri();
                        Toast.makeText(MainActivity.this,
                                uri == null ? "Photo saved" : "Photo saved to gallery",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(ImageCaptureException exception) {
                        Toast.makeText(MainActivity.this, "Capture failed: " + exception.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
