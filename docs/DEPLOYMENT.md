# SN CLOUD PHONE — Deployment & Root Setup Guide

This repository contains **both**:
1. **SN Cloud Phone Android Client** (`app/`): A deep dark + Electric Blue Jetpack Compose control console that connects strictly to your live HTTPS FastAPI backend. It never fakes root, CPU/RAM metrics, installed apps, or screen streaming.
2. **Real FastAPI KVM Backend** (`backend/`, `deploy/`, `scripts/`): Ready to deploy on an **Ubuntu 22.04/24.04 Linux VPS with KVM**.

> **Important:** Standard cloud app containers and ordinary Docker containers **cannot** run the Android 14 Emulator without `/dev/kvm` hardware virtualization.

## Server Requirements
- Ubuntu 22.04 / 24.04 LTS
- 4–8 vCPU, 8–16 GB RAM, 60–100 GB SSD
- `/dev/kvm` enabled (verify with `ls -la /dev/kvm` and `kvm-ok`)

## 1. Install Android 14 Emulator
```bash
chmod +x scripts/install_android_emulator.sh
./scripts/install_android_emulator.sh
```

## 2. Configure Compatible Magisk Root (Persistent)
1. Use the `google_apis` (non-Play-Store userdebug) Android 14 x86_64 system image (`system-images;android-34;google_apis;x86_64`).
2. Start the emulator once with `-writable-system`.
3. Install the official Magisk APK inside the emulator and patch the compatible AVD `ramdisk.img` using `rootAVD` or official Magisk patching steps.
4. Keep a backup of the original `ramdisk.img` before patching.
5. Restart the emulator and verify genuinely via private loopback ADB:
   ```bash
   adb -s emulator-5554 shell su -c id
   ```
   Expected output: `uid=0(root) gid=0(root) ...`
6. Confirm root persists across a full emulator stop/start cycle.

## 3. Configure FastAPI Backend & Owner Credentials
```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt

# Generate a scrypt password hash (never store plaintext passwords)
python -c "from app.security.validation import hash_password; print(hash_password('REPLACE_WITH_STRONG_PASSWORD'))"
```
Copy `deploy/env.vps.example` to `deploy/env.vps` and set:
- `SN_OWNER_USERNAME`
- `SN_OWNER_PASSWORD_HASH` (output from above)
- `SN_SESSION_SECRET` (`openssl rand -hex 32`)
- `SN_ALLOWED_ORIGINS` (your HTTPS domain)
- `SN_WEBRTC_STREAM_URL` (your WebRTC gateway URL served over HTTPS)

Run backend bound strictly to localhost:
```bash
uvicorn app.main:app --host 127.0.0.1 --port 8000
```

## 4. Enable HTTPS with Nginx (Keep ADB Private)
- Copy `deploy/nginx/sn-cloud-phone.conf` to `/etc/nginx/sites-available/sn-cloud-phone`
- Update `server_name` and run `sudo certbot --nginx -d cloud.yourdomain.com`
- Ensure firewall blocks ports `5037`, `5554`, `5555`, and `8000` from the public internet.

## 5. Connect from the SN Cloud Phone App
1. Open **SN Cloud Phone** on Android.
2. Enter your HTTPS server URL (e.g., `https://cloud.yourdomain.com`).
3. Sign in with your owner username and password.
4. Run **START PHONE**, verify root with **Verify Root (`adb shell su -c id`)**, and start your WebRTC stream session.

## Troubleshooting
| Error Code | Cause & Fix |
|---|---|
| `SERVER_OFFLINE` | Verify FastAPI is running on `127.0.0.1:8000` and Nginx HTTPS proxy is active. |
| `EMULATOR_NOT_INSTALLED` | Check `ANDROID_SDK_ROOT` and run `scripts/install_android_emulator.sh`. |
| `KVM_UNAVAILABLE` | Enable nested virtualization/KVM on VPS and add user to `kvm` group. |
| `IMAGE_MISSING` | Confirm AVD `sn_pixel_cloud_api34` exists via `avdmanager list avd`. |
| `STREAM_DISCONNECTED` | Configure `SN_WEBRTC_STREAM_URL` and verify WebRTC gateway is running. |
| `ADB_FAILURE` | Run `adb devices` on VPS to check `emulator-5554` is online. |

## Verification Checklist
1. Owner login & logout
2. Unauthorized access blocked (`401`)
3. Android emulator start / stop / restart
4. Android 14 boot completion (`sys.boot_completed=1`)
5. Genuine `su -c id` returning `uid=0(root)`
6. Magisk installed & persistent after restart
7. Live WebRTC streaming & reconnection
8. Remote tap / double tap / long press / swipe / scroll / keyboard / Back / Home / Recents
9. APK upload & install / uninstall / launch / force stop / clear data
10. File upload / download / mkdir / rename / delete confirmation
