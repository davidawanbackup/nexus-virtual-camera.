# NEXUS Virtual Camera — Preview Edition

Starter Android Studio project for Infinix Note 40 / Android 16.

## Included
- CameraX live preview
- Switch front/rear camera
- Pick and preview a video from the Android document picker
- Start/stop preview controls
- Dark NEXUS UI

## Important limitation
This app previews a camera or selected gallery video inside its own UI. It does **not**
register a system-wide virtual camera and cannot replace the camera in WhatsApp,
Zoom, or other apps on a normal non-rooted phone. Android restricts system virtual-camera
creation to privileged/system-level capabilities.

## Build
1. Install Android Studio with Android SDK Platform 36 and JDK 17.
2. Extract this project.
3. In Android Studio choose **Open** and select the `NEXUS-Virtual-Camera` folder.
4. Allow Gradle sync and dependency downloads.
5. Connect the Infinix with USB debugging enabled.
6. Press Run, or choose Build > Build Bundle(s) / APK(s) > Build APK(s).

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Device
Detected target from ADB:
- Model: Infinix X6853
- Android: 16
- SDK: 36
- Build: X6853-16.3.0.160SP10(OP005PF001AZ)


## Cloud build with GitHub Actions (no Android Studio required)
1. Create a GitHub repository and upload the contents of this project.
2. Open the repository's **Actions** tab.
3. Select **Build NEXUS Virtual Camera APK** and click **Run workflow** (or push to `main`).
4. When the run finishes, open it and download the `NEXUS-Virtual-Camera-debug-apk` artifact.
5. Extract the artifact to get `app-debug.apk`.

The workflow provisions JDK 17, Android SDK, and Gradle 8.11.1 on the cloud runner.
