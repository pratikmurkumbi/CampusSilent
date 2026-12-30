# CampusSilent

Native Android Java app that registers one system-managed geofence and applies a total-silence profile on entry.

## Features
- Capture the current GPS location as the campus centre.
- Select 50 m, 200 m, 500 m, or 1 km radius.
- Android geofence entry: enable DND total interruption filter, set ringer to silent, and set ring, notification, alarm, and system stream volumes to zero.
- Geofence exit: restore the saved pre-entry ringer mode, DND filter, and stream volumes.
- Re-register the geofence after device boot when Android delivers BOOT_COMPLETED.
- No permanent foreground service or continuous GPS loop.

## Important Android behavior
- Grant precise location and background location. Android may require background location to be enabled separately in App info.
- Grant CampusSilent Do Not Disturb access from the app's button.
- Alarm volume is intentionally set to zero while inside the geofence. This can make alarms inaudible.
- Android geofence transitions are not instant and may be delayed by a few minutes.
- Force Stop from Android Settings disables normal app components and can prevent geofence handling until the app is launched again.
- OEM battery management may delay events. Test on the target device before relying on it.
- The initial version uses a GPS capture button for the campus centre; an interactive map pin picker is not included yet.

## Build
Requires JDK 17 and Android SDK platform 35. From this directory:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow is included at `.github/workflows/android.yml`. Push this project to a GitHub repository and run the **Build CampusSilent APK** workflow. Download the `CampusSilent-debug-apk` artifact from the completed workflow run.
