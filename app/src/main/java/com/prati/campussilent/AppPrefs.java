package com.prati.campussilent;

import android.content.Context;
import android.content.SharedPreferences;

final class AppPrefs {
    static final String FILE = "campus_silent";
    static final String LAT = "latitude";
    static final String LNG = "longitude";
    static final String RADIUS = "radius";
    static final String ENABLED = "enabled";
    static final String INSIDE = "inside";
    static final String SNAPSHOT = "snapshot_saved";

    private AppPrefs() {}
    static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
