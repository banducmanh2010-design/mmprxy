# PulseProxy Ephemeral — Android native

Kotlin + Jetpack Compose. minSdk 28 (Android 9), compileSdk/targetSdk 35 (Android 15).

## Features in this safe local-inventory build
- Glass-style dashboard and animated horizontal mode selector.
- Local proxy metadata list, search, and manual selection for reference.
- Disposable local session IDs, Burn & New, and purge.
- Android Storage Access Framework import and JSON export.
- No VPN service, proxy forwarding, network routing, real IP rotation, or browser fingerprint spoofing.

## Build
Install JDK 17, Android SDK Platform 35, Build Tools 35, and Gradle 8.9+.

```sh
cd android-native
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

Release: `gradle assembleRelease`. Configure a private signing key before distributing a release build; never commit keystores or passwords.

Test on Android 9–15: launch, horizontal navigation, search/select records, Burn & New, purge, and SAF import/export.
