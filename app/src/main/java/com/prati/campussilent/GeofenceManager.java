package com.prati.campussilent;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;

final class GeofenceManager {
    static final String REQUEST_ID = "campus_boundary";
    private GeofenceManager() {}

    static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, GeofenceReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_MUTABLE;
        return PendingIntent.getBroadcast(context, 4102, intent, flags);
    }

    static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    static void register(Context context, double lat, double lng, float radius, Runnable success, java.util.function.Consumer<Exception> failure) {
        if (!hasLocationPermission(context)) {
            failure.accept(new SecurityException("Location permission is missing.")); return;
        }
        Geofence fence = new Geofence.Builder()
                .setRequestId(REQUEST_ID)
                .setCircularRegion(lat, lng, radius)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER | Geofence.GEOFENCE_TRANSITION_EXIT)
                .setLoiteringDelay(60_000)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .build();
        GeofencingRequest request = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER | GeofencingRequest.INITIAL_TRIGGER_EXIT)
                .addGeofence(fence).build();
        LocationServices.getGeofencingClient(context).addGeofences(request, pendingIntent(context))
                .addOnSuccessListener(unused -> success.run())
                .addOnFailureListener(failure::accept);
    }

    static void remove(Context context) {
        LocationServices.getGeofencingClient(context).removeGeofences(pendingIntent(context));
    }
}
