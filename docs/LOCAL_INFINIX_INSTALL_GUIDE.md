# SN Cloud Phone — Free Local Android Installation Guide (Infinix X6871)

Designed specifically for **Infinix X6871 (Android 16, 8 GB RAM, 256 GB Storage, ARM64)** with **zero VPS, zero hosting, zero API keys, and zero mandatory internet**.

## Build & Install APK

1. Open this project in **Android Studio** (or export the APK from AI Studio Build Settings).
2. Let Gradle sync automatically (Kotlin + Jetpack Compose + Room + DataStore + Coil).
3. Run **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Copy `app-debug.apk` to your Infinix X6871 and open it to install (allow **Install unknown apps** when prompted by Android 16).

## Honest Hardware Notes

- **Realistic Phone Mode**: Multi-page home screen, custom wallpapers, folders, widgets, live Status Bar, pull-down Quick Settings (with real Torch toggle), App Drawer, and Navigation Bar launch real installed apps directly on your phone.
- **Local Profiles**: Each profile saves its own wallpaper, grid layout, shortcuts/folders, and isolated SN storage folder under app-scoped internal storage. They share the host Android 16 OS unless hardware virtualization is exposed.
- **Android 14 Virtual Device**: Checked live via ARM64 ABI, `/dev/kvm`, Android Virtualization Framework (`AVF`), and `MANAGE_VIRTUAL_MACHINE`. Unrooted/unprivileged Android 16 phones block third-party apps from booting a separate Android 14 VM; the app reports this honestly instead of simulating Android 14.
- **Root Manager**: Checks real `su` binary and Magisk presence and runs `su -c id` only when you tap **Verify Root**. Displays `ROOT NOT AVAILABLE` on unrooted devices.
- **File Manager (SAF)**: Pick Downloads, Documents, Pictures, or Movies using Android Storage Access Framework — supports Copy, Move, Paste, Create Folder, Rename, Delete, Share, and APK Installer with no broad storage permissions.
