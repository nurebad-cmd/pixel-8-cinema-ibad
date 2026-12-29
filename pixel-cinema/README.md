# Pixel Cinema — Phase 1 Starter

Android-native diagnostic starter for Google Pixel 8.

- Package: `com.pixelcinema.app`
- Kotlin + Jetpack Compose
- Camera2 capability scanner
- Video encoder capability inventory
- GitHub Actions debug APK build

## Build from GitHub Actions

1. Upload the contents of this project to the root of `nurebad-cmd/pixel-8-cinema-ibad`.
2. Open the repository's **Actions** tab.
3. Select **Android Build** and run it, or push a commit to `main`.
4. When the run succeeds, open the run and download the `pixel-cinema-debug-apk` artifact.
5. Install the APK on the Pixel 8 and grant camera permission.
6. Tap **Scan Pixel 8 capabilities** and share the report.

## Current scope

This is Phase 1 only. It inventories Android-reported camera characteristics, output sizes, high-speed FPS ranges and video encoder ranges. It does not yet implement recording, manual camera controls, LUT processing or color grading.

## Important validation note

Build success on GitHub Actions is not proof of device compatibility. The report must be collected on the target Pixel 8, and supported stream combinations must be tested in actual Camera2 capture sessions.
