#!/usr/bin/env bash
set -euo pipefail

# SN CLOUD PHONE — Ubuntu 22.04/24.04 KVM & Android 14 Emulator Setup Script

echo "[1/5] Checking hardware virtualization (KVM)..."
if [ ! -e /dev/kvm ]; then
  echo "ERROR: /dev/kvm not found. Enable VT-x/AMD-V or choose a VPS with nested KVM enabled."
  exit 1
fi
ls -la /dev/kvm

echo "[2/5] Installing system dependencies..."
sudo apt-get update
sudo apt-get install -y openjdk-17-jdk unzip wget cpu-checker qemu-kvm libvirt-daemon-system libvirt-clients bridge-utils python3-venv python3-pip nginx certbot python3-certbot-nginx

kvm-ok || echo "WARNING: kvm-ok returned non-zero; verify KVM group membership."
sudo usermod -aG kvm "$USER" || true

echo "[3/5] Installing Android SDK Command-Line Tools..."
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
sudo mkdir -p "$ANDROID_SDK_ROOT/cmdline-tools"
sudo chown -R "$USER:$USER" "$ANDROID_SDK_ROOT"

cd /tmp
wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O cmdline-tools.zip
unzip -qo cmdline-tools.zip
rm -rf "$ANDROID_SDK_ROOT/cmdline-tools/latest"
mv cmdline-tools "$ANDROID_SDK_ROOT/cmdline-tools/latest"
rm -f cmdline-tools.zip

export PATH="$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools:$ANDROID_SDK_ROOT/emulator:$PATH"

echo "[4/5] Installing Android 14 (API 34) Platform, Emulator & System Image..."
yes | sdkmanager --licenses > /dev/null
sdkmanager "platform-tools" "emulator" "platforms;android-34" "system-images;android-34;google_apis;x86_64"

echo "[5/5] Creating AVD: sn_pixel_cloud_api34..."
echo "no" | avdmanager create avd \
  -n sn_pixel_cloud_api34 \
  -k "system-images;android-34;google_apis;x86_64" \
  -d "pixel_7" \
  --force

echo "Done! Verify image compatibility before patching ramdisk with Magisk."
echo "Keep ADB private on 127.0.0.1 and NEVER expose ports 5037/5554/5555 publicly."
