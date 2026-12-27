# Troubleshooting Guide

- **KVM MISSING (`/dev/kvm` not found)**: Confirm nested virtualization is enabled in your VPS BIOS/hypervisor panel and `kvm-ok` reports KVM acceleration can be used.
- **No Remote Provider Connected**: Enter your HTTPS backend URL and owner credentials in the **Phones** tab. Without a real compute server, only **Local Android Tools** (Device Info, Root Checker, Apps, SAF Files) are active.
- **Device Stuck on STARTING**: Check emulator stderr logs and ensure the host has enough free RAM and swap headroom for the requested `ram_mb`.
- **Session Expired (401)**: Bearer tokens are kept strictly in memory and expire after 8 hours. Sign in again to reconnect.
- **Root Check Shows INACTIVE**: Verify the AVD uses a `google_apis` userdebug or Magisk-patched ramdisk image.
