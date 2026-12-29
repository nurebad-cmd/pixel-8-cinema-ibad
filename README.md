# Pixel Cinema — Phase 2

Android-native camera preview prototype for Google Pixel 8.

## Included in this phase
- CameraX live preview
- Back/front camera switch
- Zoom ratio control
- Exposure compensation control
- Existing Phase 1 capability diagnostic screen

## Not yet implemented
Manual ISO/shutter/focus, video recording, live LUT processing, HDR pipeline, and Color Studio. These require separate capture-session and encoder validation on the physical Pixel 8.

## Build
The repository GitHub Actions workflow builds `:app:assembleDebug` with Java 17 and Gradle 8.9.
