package com.prati.campussilent;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.LocationServices;

public class MainActivity extends Activity {
    private static final int REQ_LOCATION = 71;
    private TextView locationText, statusText;
    private RadioGroup radiusGroup;
    private double latitude, longitude;
    private float radius = 200f;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        loadSaved();
        updateStatus();
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView label(String value, int size) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(0xFF172033); return t;
    }
    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(22)); root.setBackgroundColor(0xFFF4F7FB);
        TextView title = label("CampusSilent", 28); title.setTypeface(null, 1); root.addView(title);
        TextView sub = label("Automatic campus sound control", 14); sub.setTextColor(0xFF64748B); root.addView(sub);
        addSpace(root, 22);
        TextView section = label("CAMPUS LOCATION", 12); section.setTextColor(0xFF64748B); section.setTypeface(null, 1); root.addView(section);
        locationText = label("No campus location saved", 15); locationText.setPadding(0, dp(12), 0, dp(12)); root.addView(locationText);
        Button locate = new Button(this); locate.setText("Use my current location"); root.addView(locate);
        locate.setOnClickListener(v -> captureLocation());
        addSpace(root, 18);
        TextView radiusTitle = label("BOUNDARY RADIUS", 12); radiusTitle.setTextColor(0xFF64748B); radiusTitle.setTypeface(null, 1); root.addView(radiusTitle);
        radiusGroup = new RadioGroup(this); radiusGroup.setOrientation(RadioGroup.VERTICAL);
        int[][] choices = {{50, 0}, {200, 0}, {500, 0}, {1000, 0}};
        for (int[] c : choices) { RadioButton rb = new RadioButton(this); rb.setId(c[0]); rb.setText(c[0] == 1000 ? "1 kilometre" : c[0] + " metres"); radiusGroup.addView(rb); }
        radiusGroup.check(200); root.addView(radiusGroup);
        radiusGroup.setOnCheckedChangeListener((g, id) -> radius = id);
        addSpace(root, 12);
        statusText = label("Monitoring is off", 14); statusText.setPadding(0, dp(8), 0, dp(8)); root.addView(statusText);
        Button start = new Button(this); start.setText("Save campus & start monitoring"); root.addView(start); start.setOnClickListener(v -> startMonitoring());
        Button stop = new Button(this); stop.setText("Stop monitoring"); root.addView(stop); stop.setOnClickListener(v -> stopMonitoring());
        Button policy = new Button(this); policy.setText("Grant Do Not Disturb access"); root.addView(policy);
        policy.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
        TextView note = label("Note: Total Silence also mutes alarms while inside the boundary. Keep an independent backup alarm if needed.", 12);
        note.setTextColor(0xFF9A3412); note.setPadding(0, dp(16), 0, 0); root.addView(note);
        setContentView(root);
    }
    private void addSpace(LinearLayout root, int h) { View v = new View(this); root.addView(v, new LinearLayout.LayoutParams(1, dp(h))); }
    private void loadSaved() {
        android.content.SharedPreferences p = AppPrefs.get(this);
        latitude = Double.longBitsToDouble(p.getLong(AppPrefs.LAT, Double.doubleToLongBits(0)));
        longitude = Double.longBitsToDouble(p.getLong(AppPrefs.LNG, Double.doubleToLongBits(0)));
        radius = p.getFloat(AppPrefs.RADIUS, 200f); radiusGroup.check((int)radius);
        if (latitude != 0 || longitude != 0) showLocation();
    }
    private void showLocation() { locationText.setText(String.format(java.util.Locale.US, "Saved: %.6f, %.6f", latitude, longitude)); }
    private void captureLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION); return;
        }
        LocationServices.getFusedLocationProviderClient(this).getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location == null) { Toast.makeText(this, "Location unavailable. Turn on GPS and try again.", Toast.LENGTH_LONG).show(); return; }
                    latitude = location.getLatitude(); longitude = location.getLongitude(); showLocation();
                }).addOnFailureListener(e -> Toast.makeText(this, "Could not get location: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
    private void startMonitoring() {
        if (latitude == 0 && longitude == 0) { Toast.makeText(this, "Save your campus location first.", Toast.LENGTH_LONG).show(); return; }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION); return;
        }
        if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Allow background location in App info > Permissions, then tap Start again.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + getPackageName()))); return;
        }
        if (!SoundController.hasPolicyAccess(this)) {
            Toast.makeText(this, "Grant Do Not Disturb access, then tap Start again.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)); return;
        }
        radius = radiusGroup.getCheckedRadioButtonId();
        AppPrefs.get(this).edit()
                .putLong(AppPrefs.LAT, Double.doubleToLongBits(latitude))
                .putLong(AppPrefs.LNG, Double.doubleToLongBits(longitude))
                .putFloat(AppPrefs.RADIUS, radius).apply();
        GeofenceManager.register(this, latitude, longitude, radius, () -> {
            AppPrefs.get(this).edit().putBoolean(AppPrefs.ENABLED, true).apply();
            statusText.setText("Monitoring active • " + (int)radius + " m radius");
            Toast.makeText(this, "Campus monitoring enabled", Toast.LENGTH_SHORT).show();
        }, error -> Toast.makeText(this, "Could not register geofence: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }
    private void stopMonitoring() {
        GeofenceManager.remove(this); SoundController.exit(this);
        AppPrefs.get(this).edit().putBoolean(AppPrefs.ENABLED, false).putBoolean(AppPrefs.INSIDE, false).apply();
        statusText.setText("Monitoring is off");
        Toast.makeText(this, "Campus monitoring stopped", Toast.LENGTH_SHORT).show();
    }
    private void updateStatus() { if (AppPrefs.get(this).getBoolean(AppPrefs.ENABLED, false)) statusText.setText("Monitoring active • " + (int)radius + " m radius"); }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_LOCATION && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) captureLocation();
        else if (requestCode == REQ_LOCATION) Toast.makeText(this, "Location permission is required.", Toast.LENGTH_LONG).show();
    }
}
