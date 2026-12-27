#!/usr/bin/env bash
set -euo pipefail

# SN CLOUD PHONE — Android SDK & Multi-Version System Image Setup (12/13/14)
SDK_ROOT="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
CMDLINE_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"

mkdir -p "$SDK_ROOT/cmdline-tools"
if [[ ! -d "$SDK_ROOT/cmdline-tools/latest" ]]; then
  curl -fsSL "$CMDLINE_URL" -o /tmp/cmdline-tools.zip
  unzip -q /tmp/cmdline-tools.zip -d /tmp/cmdline-tmp
  mv /tmp/cmdline-tmp/cmdline-tools "$SDK_ROOT/cmdline-tools/latest"
  rm -rf /tmp/cmdline-tools.zip /tmp/cmdline-tmp
fi

export PATH="$SDK_ROOT/cmdline-tools/latest/bin:$SDK_ROOT/platform-tools:$PATH"

yes | sdkmanager --sdk_root="$SDK_ROOT" --licenses
sdkmanager --sdk_root="$SDK_ROOT" \
  "platform-tools" \
  "emulator" \
  "system-images;android-31;google_apis;x86_64" \
  "system-images;android-33;google_apis;x86_64" \
  "system-images;android-34;google_apis;x86_64"

echo "Android 12/13/14 x86_64 images installed under $SDK_ROOT"
