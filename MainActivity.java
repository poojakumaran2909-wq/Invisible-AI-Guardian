package com.leadingedge.womensafety;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_CODE = 100;

    private FusedLocationProviderClient fusedLocationClient;

    // 🔒 FLAGS
    private boolean shakeDetected = false;
    private boolean alertAlreadySent = false;
    private boolean liveTrackingStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        // 🔔 SHAKE DETECTOR
        new ShakeDetector(this, () -> {

            if (alertAlreadySent) return;

            shakeDetected = true;
            Toast.makeText(
                    this,
                    "SHAKE DETECTED",
                    Toast.LENGTH_SHORT
            ).show();

            checkAndTrigger();
        });
    }

    /* ---------------- CHECK AND TRIGGER ---------------- */
    private void checkAndTrigger() {

        if (alertAlreadySent) return;

        if (shakeDetected && TimeUtil.isUnusualTime()) {

            alertAlreadySent = true;

            Toast.makeText(
                    this,
                    "SHAKE + TIME CONFIRMED",
                    Toast.LENGTH_LONG
            ).show();

            confirmDanger();
        }
    }

    /* ---------------- CONFIRM DANGER ---------------- */
    private void confirmDanger() {

        Toast.makeText(
                this,
                "DANGER CONFIRMED",
                Toast.LENGTH_LONG
        ).show();

        new Handler().postDelayed(
                this::triggerEmergency,
                5000
        );
    }

    /* ---------------- LIVE LOCATION TRIGGER ---------------- */
    private void triggerEmergency() {

        if (!checkPermissions()) {
            requestPermissions();
            return;
        }

        if (liveTrackingStarted) return;
        liveTrackingStarted = true;

        Toast.makeText(
                this,
                "LIVE LOCATION STARTED",
                Toast.LENGTH_LONG
        ).show();

        Handler handler = new Handler();

        Runnable locationRunnable = new Runnable() {
            @Override
            public void run() {

                fusedLocationClient.getLastLocation()
                        .addOnSuccessListener(location -> {
                            if (location != null) {
                                sendData(location);
                            }
                        });

                handler.postDelayed(this, 30000); // every 30 sec
            }
        };

        handler.post(locationRunnable);
    }

    /* ---------------- SEND DATA ---------------- */
    private void sendData(Location location) {

        try {
            JSONObject json = new JSONObject();
            json.put("userId", "USER_001");
            json.put("lat", location.getLatitude());
            json.put("lon", location.getLongitude());
            json.put("time", System.currentTimeMillis());
            json.put("status", "IN_DANGER");

            ApiService.sendEmergency(json.toString());

            Toast.makeText(
                    this,
                    "ALERT SENT TO BACKEND",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "JSON ERROR: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    /* ---------------- PERMISSIONS ---------------- */
    private boolean checkPermissions() {
        return ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                PERMISSION_CODE
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == PERMISSION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            triggerEmergency();
        }
    }
}
