package com.prati.campussilent;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Build;

final class SoundController {
    private static final String[] STREAM_KEYS = {"ring", "notification", "alarm", "system"};
    private SoundController() {}

    static boolean hasPolicyAccess(Context context) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        return nm != null && nm.isNotificationPolicyAccessGranted();
    }

    static void enter(Context context) {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (audio == null || nm == null) return;
        SharedPreferences prefs = AppPrefs.get(context);
        if (!prefs.getBoolean(AppPrefs.SNAPSHOT, false)) {
            SharedPreferences.Editor edit = prefs.edit();
            edit.putInt("old_ringer", audio.getRingerMode());
            edit.putInt("old_dnd", Build.VERSION.SDK_INT >= 23 ? nm.getCurrentInterruptionFilter() : NotificationManager.INTERRUPTION_FILTER_ALL);
            edit.putInt("old_ring", audio.getStreamVolume(AudioManager.STREAM_RING));
            edit.putInt("old_notification", audio.getStreamVolume(AudioManager.STREAM_NOTIFICATION));
            edit.putInt("old_alarm", audio.getStreamVolume(AudioManager.STREAM_ALARM));
            edit.putInt("old_system", audio.getStreamVolume(AudioManager.STREAM_SYSTEM));
            edit.putBoolean(AppPrefs.SNAPSHOT, true).apply();
        }
        audio.setRingerMode(AudioManager.RINGER_MODE_SILENT);
        audio.setStreamVolume(AudioManager.STREAM_RING, 0, 0);
        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0);
        audio.setStreamVolume(AudioManager.STREAM_ALARM, 0, 0);
        audio.setStreamVolume(AudioManager.STREAM_SYSTEM, 0, 0);
        if (hasPolicyAccess(context)) nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
    }

    static void exit(Context context) {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        SharedPreferences prefs = AppPrefs.get(context);
        if (audio == null || nm == null || !prefs.getBoolean(AppPrefs.SNAPSHOT, false)) return;
        audio.setStreamVolume(AudioManager.STREAM_RING, prefs.getInt("old_ring", audio.getStreamMaxVolume(AudioManager.STREAM_RING)), 0);
        audio.setStreamVolume(AudioManager.STREAM_NOTIFICATION, prefs.getInt("old_notification", audio.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)), 0);
        audio.setStreamVolume(AudioManager.STREAM_ALARM, prefs.getInt("old_alarm", audio.getStreamMaxVolume(AudioManager.STREAM_ALARM)), 0);
        audio.setStreamVolume(AudioManager.STREAM_SYSTEM, prefs.getInt("old_system", audio.getStreamMaxVolume(AudioManager.STREAM_SYSTEM)), 0);
        if (hasPolicyAccess(context)) nm.setInterruptionFilter(prefs.getInt("old_dnd", NotificationManager.INTERRUPTION_FILTER_ALL));
        audio.setRingerMode(prefs.getInt("old_ringer", AudioManager.RINGER_MODE_NORMAL));
        prefs.edit().putBoolean(AppPrefs.SNAPSHOT, false).apply();
    }
}
