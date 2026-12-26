# iOS-6-Remastered Theme

An Android home-screen launcher inspired by the visual language of iOS 6, targeting Android 4.0 (API 14) through Android 7.0 (API 24).

## Current scope
- Classic blue iOS-6-inspired home screen and dock
- App grid populated from installed launchable apps
- Launch apps by tapping their icons
- Long-press an app for its name
- Lightweight Java implementation; no AndroidX dependency

## Important Android limitations
A normal third-party app cannot replace Android's system Settings, notification shade, status bar, or secure lock screen on Android 4–7. This project is a home-screen launcher, not a system-wide ROM/theme. The requested large iOS-27-style lock-screen clock is not included in this launcher build.

## Build
Open this repository in Android Studio, or run:

```bash
./gradlew assembleDebug
```

The GitHub Actions workflow builds a debug APK on pushes and pull requests.
