# NEXUS Virtual Camera V3 — No-root Media Engine

Features:
- CameraX live preview with front/rear switching
- Gallery video selection and in-app Media3 playback
- Optional loop playback
- Foreground media playback service to continue the selected video while NEXUS is backgrounded
- Basic Android virtual-device compatibility indicators

IMPORTANT: Background playback is not a system-wide virtual camera. This app does not register a
camera device or inject gallery video into WhatsApp, the stock Camera app, Instagram, or other apps.
The compatibility indicators are not proof of third-party virtual-camera registration support.
A normal unrooted app cannot add a Camera HAL or grant itself privileged system permissions.

Cloud build:
1. Upload this whole folder `NEXUS-Virtual-Camera-V3` to the repository root.
2. Upload `.github/workflows/android-build.yml` to the repository root (not inside the project folder).
3. Open Actions and run `Build NEXUS Virtual Camera V3`.
4. Download artifact `NEXUS-Virtual-Camera-V3-debug-apk`.

Install:
`adb install -r app-debug.apk`

Toolchain: AGP 8.10.1, Kotlin 2.1.20, Gradle 8.11.1, JDK 17, compileSdk 36, targetSdk 35.
