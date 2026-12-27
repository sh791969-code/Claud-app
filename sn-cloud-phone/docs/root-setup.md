# Root & Magisk Setup

SN Cloud Phone never simulates root access. Root status is verified live by running `adb -s emulator-<port> shell su -c id` and checking for `uid=0` plus `which magisk`.

## Enabling Real Root on Userdebug Images

1. Provision the virtual device using a `google_apis` (userdebug) system image with **Enable Root** switched on (`-writable-system`).
2. Patch the ramdisk image with a compatible Magisk release on the host (e.g., via `rootAVD` on an authorized host).
3. Restart the virtual device and tap **Check Root** in the Android app to verify real `uid=0` output.

If a device does not have a working `su` binary, the app honestly displays `INACTIVE`.
