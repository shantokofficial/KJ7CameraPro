package com.shantokofficial.kj7camerapro;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.camera.core.CameraInfo;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ZoomState;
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
    private int exposureIndex = 0;
    private float linearZoom = 0f;
    private Button flashButton;
    private TextView statusText;
    private TextView zoomText;
    private TextView exposureText;
    private int minExposure = 0;
    private int maxExposure = 0;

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
        statusText.setPadding(8, 8, 8, 4);
        root.addView(statusText);

        LinearLayout zoomControls = new LinearLayout(this);
        zoomControls.setGravity(Gravity.CENTER);
        zoomText = makeInfoText("Zoom 1.0x");
        Button zoomOut = new Button(this);
        zoomOut.setText("Zoom −");
        zoomOut.setOnClickListener(v -> changeZoom(-0.1f));
        Button zoomIn = new Button(this);
        zoomIn.setText("Zoom +");
        zoomIn.setOnClickListener(v -> changeZoom(0.1f));
        zoomControls.addView(zoomOut);
        zoomControls.addView(zoomText);
        zoomControls.addView(zoomIn);
        root.addView(zoomControls);

        LinearLayout exposureControls = new LinearLayout(this);
        exposureControls.setGravity(Gravity.CENTER);
        exposureText = makeInfoText("EV 0");
        Button evDown = new Button(this);
        evDown.setText("EV −");
        evDown.setOnClickListener(v -> changeExposure(-1));
        Button evUp = new Button(this);
        evUp.setText("EV +");
        evUp.setOnClickListener(v -> changeExposure(1));
        exposureControls.addView(evDown);
        exposureControls.addView(exposureText);
        exposureControls.addView(evUp);
        root.addView(exposureControls);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(4, 4, 4, 16);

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

    private TextView makeInfoText(String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(0xFFFFFFFF);
        text.setGravity(Gravity.CENTER);
        text.setMinWidth(76);
        return text;
    }

    private void startCamera() {
        try {
            cameraController = new LifecycleCameraController(this);
            cameraController.setEnabledUseCases(CameraController.IMAGE_CAPTURE);
            cameraController.setCameraSelector(CameraSelector.DEFAULT_BACK_CAMERA);
            cameraController.bindToLifecycle(this);
            previewView.setController(cameraController);
            observeCameraInfo();
            statusText.setText("KJ7 CAMERA PRO  •  READY");
        } catch (Exception e) {
            statusText.setText("Camera unavailable: " + e.getMessage());
        }
    }

    private void observeCameraInfo() {
        if (cameraController == null) return;
        CameraInfo info = cameraController.getCameraInfo();
        if (info == null) return;
        info.getZoomState().observe(this, state -> {
            if (state != null) {
                zoomText.setText(String.format(Locale.US, "%.1fx", state.getZoomRatio()));
            }
        });
        minExposure = info.getExposureState().getExposureCompensationRange().getLower();
        maxExposure = info.getExposureState().getExposureCompensationRange().getUpper();
        exposureIndex = Math.max(minExposure, Math.min(maxExposure, exposureIndex));
        cameraController.setExposureCompensationIndex(exposureIndex);
        updateExposureText();
    }

    private void changeZoom(float delta) {
        if (cameraController == null) return;
        linearZoom = Math.max(0f, Math.min(1f, linearZoom + delta));
        cameraController.setLinearZoom(linearZoom);
    }

    private void changeExposure(int delta) {
        if (cameraController == null || minExposure == maxExposure) {
            Toast.makeText(this, "Exposure adjustment is not supported", Toast.LENGTH_SHORT).show();
            return;
        }
        exposureIndex = Math.max(minExposure, Math.min(maxExposure, exposureIndex + delta));
        cameraController.setExposureCompensationIndex(exposureIndex);
        updateExposureText();
    }

    private void updateExposureText() {
        exposureText.setText("EV " + exposureIndex);
    }

    private void switchCamera() {
        if (cameraController == null) return;
        frontCamera = !frontCamera;
        try {
            cameraController.setCameraSelector(frontCamera
                    ? CameraSelector.DEFAULT_FRONT_CAMERA
                    : CameraSelector.DEFAULT_BACK_CAMERA);
            linearZoom = 0f;
            cameraController.setLinearZoom(linearZoom);
            observeCameraInfo();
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
