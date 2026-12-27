# Android Virtual Device Setup

SN Cloud Phone supports independent virtual Android instances across:

- **Android 12 (API 31)**: `system-images;android-31;google_apis;x86_64`
- **Android 13 (API 33)**: `system-images;android-33;google_apis;x86_64`
- **Android 14 (API 34)**: `system-images;android-34;google_apis;x86_64`

Each virtual device created via the Android app gets its own isolated AVD directory under `AVD_BASE_DIR`, its own virtual disk (`userdata-qemu.img`), and a unique loopback console port (`5554, 5556, ...`). Cloning copies the isolated AVD directory and allocates a new port so both devices persist data independently.
