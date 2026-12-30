package com.prati.campussilent;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        SharedPreferences p = AppPrefs.get(context);
        if (!p.getBoolean(AppPrefs.ENABLED, false)) return;
        double lat = Double.longBitsToDouble(p.getLong(AppPrefs.LAT, Double.doubleToLongBits(0)));
        double lng = Double.longBitsToDouble(p.getLong(AppPrefs.LNG, Double.doubleToLongBits(0)));
        float radius = p.getFloat(AppPrefs.RADIUS, 200f);
        if (lat == 0 && lng == 0) return;
        GeofenceManager.register(context, lat, lng, radius, () -> {}, error -> {});
    }
}
