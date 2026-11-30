# MMPRXY Android

MMPRXY is an installable Android application built with React + Capacitor. The Android APK wraps the local profile-management interface in an Android WebView; it is an APK app, not a hosted website or PWA.

## Build APK automatically

GitHub Actions builds a debug APK on every push to `main` and publishes it as a GitHub Release. Open the repository's **Releases** page and download `MMPRXY-android-debug.apk`.

## Build locally

Requirements: Node.js 20, Java 17, Android SDK.

```bash
npm install
npm run build
npx cap add android
npx cap sync android
cd android
./gradlew assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## App scope and privacy

- Profile records are stored locally on the device using WebView local storage.
- Import/export handles JSON and CSV profile metadata.
- Profile selection/rotation is a local UI simulation only.
- The app does not connect through proxy endpoints, change network routes, spoof browser fingerprints, or validate remote proxies.
- Do not store passwords, access tokens, or private credentials in profile records.

## Android compatibility

The generated app uses Capacitor 6 and Android's WebView. The workflow builds with Java 17 and Android SDK on GitHub-hosted runners.
