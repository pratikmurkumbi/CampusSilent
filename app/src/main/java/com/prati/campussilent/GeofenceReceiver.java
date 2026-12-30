package com.prati.campussilent;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

public class GeofenceReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        GeofencingEvent event = GeofencingEvent.fromIntent(intent);
        if (event == null || event.hasError()) return;
        int transition = event.getGeofenceTransition();
        if (transition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            SoundController.enter(context);
            AppPrefs.get(context).edit().putBoolean(AppPrefs.INSIDE, true).apply();
        } else if (transition == Geofence.GEOFENCE_TRANSITION_EXIT) {
            SoundController.exit(context);
            AppPrefs.get(context).edit().putBoolean(AppPrefs.INSIDE, false).apply();
        }
    }
}
