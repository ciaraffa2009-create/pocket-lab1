# PocketLab Android Starter

A Kotlin + Jetpack Compose Android project scaffold for the PocketLab hardware/security diagnostics app.

## Included and implemented in this starter
- Dark Material 3 PocketLab UI and navigation tabs
- Device/manufacturer/Android information
- Flashlight control (device hardware permitting)
- Vibration test
- Enumerated Android sensors list
- NFC hardware availability detection
- Offline PIN sample strength length check
- Basic local lockout-defense simulation (not targeting real devices)
- In-memory event log

## Not implemented yet (explicitly shown in UI)
BLE scanning, NFC tag reading, USB enumeration/serial, IR accessory support, network/DNS diagnostics, detailed security audit, persistent database, report export, sensor live graphs, robust PIN pattern/entropy analysis, and complete testing.

## Build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this directory as a project.
3. Allow Gradle sync to finish.
4. Build > Build APK(s).

Or from a machine with Gradle/Android SDK installed: `gradle assembleDebug` (a Gradle wrapper is not bundled in this initial archive).
APK output is normally `app/build/outputs/apk/debug/app-debug.apk`.

## Safety
Attack Lab functions are offline educational simulations only. This starter does not send login attempts to real devices, automate lock-screen attacks, or implement access bypass.

## Status
This is a starter source package, not a tested release. Compilation and device testing have not been performed in this environment. Some Compose or Gradle versions may need adjustment in Android Studio.
