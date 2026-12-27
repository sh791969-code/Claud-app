# SN CLOUD PHONE — VPS-Free Local Android Edition

A 100% offline-ready, local-first Android device management app built with **Kotlin**, **Jetpack Compose**, **Room Database**, **DataStore Preferences**, **Storage Access Framework (SAF)**, and native Android APIs.

**No VPS, no paid hosting, no external backend, and no paid APIs are required.**

## Features
- **Dashboard:** Real Device Model, Android Version, RAM, Internal Storage, Battery (level/charging/temp), Network status, and 6 quick controls (`OPEN PHONE`, `DEVICE INFO`, `APP MANAGER`, `FILE MANAGER`, `ROOT MANAGER`, `SETTINGS`).
- **Local Phone Interface:** Smartphone-style home dashboard, live clock, pinned apps, Android settings shortcuts, navigation bar, and app drawer — clearly labeled as a local device interface (not a remote virtual device).
- **Device Info:** Full OS, hardware, ABI, kernel, display, RAM, storage, battery, and network specifications.
- **App Manager:** Lists real installed apps via `PackageManager`, opens apps, pins apps to local home, opens Android App Permissions settings, uninstalls via Android's confirmation dialog, and installs APKs via Android's official package installer.
- **File Manager (SAF):** Uses Android Storage Access Framework (`OpenDocumentTree`) with Room-saved folder shortcuts. Supports browsing, creating folders, renaming, deleting (with confirmation dialog), sharing, and launching APK installation via `FileProvider`.
- **Root Manager:** Passive local inspection for `su` binary & Magisk plus explicit user-triggered `su -c id` verification. Displays `ROOT NOT AVAILABLE` honestly on unrooted devices. Never simulates root and never claims automatic rooting.
- **Offline Storage:** Room Database stores activity logs, saved SAF folders, and pinned apps; DataStore stores device label and dashboard preferences.

## Build & Install (Android Studio)
1. Open this project in Android Studio (Arctic Fox / Ladybug / newer).
2. Let Gradle sync (AGP + Kotlin Compose + KSP + Room + DataStore).
3. Run on a physical Android device or emulator (`minSdk 24`, `targetSdk 36`).
4. To install APKs from inside File Manager / App Manager, Android will prompt you to enable **Install unknown apps** for **SN Cloud Phone** the first time.
