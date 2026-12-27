from __future__ import annotations

import os
import shutil
import subprocess
import time
from datetime import datetime, timezone
from pathlib import Path

from ..config import settings
from ..database import DeviceConfigRecord, SessionLocal
from ..security.validation import log_audit, run_adb


class EmulatorManager:
    def __init__(self) -> None:
        self._process: subprocess.Popen | None = None
        self._started_at: float | None = None

    def emulator_binary(self) -> str | None:
        sdk_bin = Path(settings.android_sdk_root) / "emulator" / "emulator"
        if sdk_bin.exists():
            return str(sdk_bin)
        return shutil.which("emulator")

    def kvm_available(self) -> bool:
        kvm_path = Path("/dev/kvm")
        return kvm_path.exists() and os.access(kvm_path, os.R_OK | os.W_OK)

    def adb_connected(self) -> bool:
        try:
            res = run_adb(["get-state"], timeout=5)
            return res.returncode == 0 and res.stdout.strip() == "device"
        except Exception:
            return False

    def is_boot_completed(self) -> bool:
        try:
            res = run_adb(["shell", "getprop", "sys.boot_completed"], timeout=5)
            return res.returncode == 0 and res.stdout.strip() == "1"
        except Exception:
            return False

    def uptime_seconds(self) -> int:
        if not self.adb_connected():
            return 0
        try:
            res = run_adb(["shell", "cat", "/proc/uptime"], timeout=5)
            if res.returncode == 0 and res.stdout.strip():
                return int(float(res.stdout.strip().split()[0]))
        except Exception:
            pass
        if self._started_at:
            return max(0, int(time.time() - self._started_at))
        return 0

    def get_config(self) -> DeviceConfigRecord:
        with SessionLocal() as db:
            cfg = db.get(DeviceConfigRecord, 1)
            if cfg is None:
                raise RuntimeError("Device configuration missing in database.")
            db.expunge(cfg)
            return cfg

    def status_snapshot(self, root_info: dict) -> dict:
        cfg = self.get_config()
        kvm = self.kvm_available()
        emu_bin = self.emulator_binary()
        adb_ok = self.adb_connected()
        boot_ok = self.is_boot_completed() if adb_ok else False

        error_detail = None
        if emu_bin is None:
            emu_status = "NOT_INSTALLED"
            error_detail = "Android Emulator binary not found under ANDROID_SDK_ROOT."
        elif not kvm:
            emu_status = "KVM_UNAVAILABLE"
            error_detail = "/dev/kvm is unavailable or inaccessible. Enable hardware virtualization."
        elif adb_ok and boot_ok:
            emu_status = "RUNNING"
        elif adb_ok:
            emu_status = "BOOTING"
        elif self._process is not None and self._process.poll() is None:
            emu_status = "STARTING"
        else:
            emu_status = "STOPPED"

        network_status = "DISCONNECTED"
        if boot_ok:
            try:
                net_res = run_adb(["shell", "dumpsys", "connectivity"], timeout=5)
                if "CONNECTED" in net_res.stdout:
                    network_status = "CONNECTED"
            except Exception:
                pass

        return {
            "device_name": cfg.device_name,
            "android_version": settings.android_version,
            "online": boot_ok,
            "emulator_status": emu_status,
            "boot_completed": boot_ok,
            "root_active": root_info.get("root_active", False),
            "magisk_installed": root_info.get("magisk_installed", False),
            "su_available": root_info.get("su_available", False),
            "network_status": network_status,
            "uptime_seconds": self.uptime_seconds(),
            "last_boot_time": cfg.last_boot_time,
            "adb_connected": adb_ok,
            "kvm_available": kvm,
            "error_detail": error_detail,
        }

    def start(self) -> tuple[bool, str, str]:
        emu_bin = self.emulator_binary()
        if emu_bin is None:
            return False, "EMULATOR_NOT_INSTALLED", "Android Emulator is not installed on this VPS."
        if not self.kvm_available():
            return False, "KVM_UNAVAILABLE", "/dev/kvm is missing or permission denied."
        if self.adb_connected():
            return True, "OK", "Android 14 emulator is already running."

        cfg = self.get_config()
        cmd = [
            emu_bin,
            "-avd",
            settings.avd_name,
            "-no-window",
            "-no-audio",
            "-gpu",
            "swiftshader_indirect",
            "-memory",
            str(cfg.ram_mb),
            "-cores",
            str(cfg.cpu_cores),
            "-writable-system",
            "-no-snapshot-save",
        ]
        try:
            self._process = subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
            self._started_at = time.time()
            boot_ts = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")
            with SessionLocal() as db:
                row = db.get(DeviceConfigRecord, 1)
                if row:
                    row.last_boot_time = boot_ts
                    db.commit()
            log_audit("device", "START", settings.avd_name, "OK", f"pid={self._process.pid}")
            return True, "OK", f"Emulator launch started (PID {self._process.pid}). Wait for Android 14 boot completion."
        except FileNotFoundError:
            return False, "IMAGE_MISSING", "AVD or Android 14 system image missing."
        except Exception as exc:
            log_audit("device", "START", settings.avd_name, "FAILED", str(exc))
            return False, "BOOT_FAILURE", f"Failed to start emulator: {exc}"

    def stop(self) -> tuple[bool, str, str]:
        try:
            if self.adb_connected():
                run_adb(["emu", "kill"], timeout=10)
            if self._process is not None and self._process.poll() is None:
                self._process.terminate()
                try:
                    self._process.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    self._process.kill()
            self._process = None
            log_audit("device", "STOP", settings.avd_name, "OK")
            return True, "OK", "Cloud phone shutdown requested."
        except Exception as exc:
            log_audit("device", "STOP", settings.avd_name, "FAILED", str(exc))
            return False, "ADB_FAILURE", f"Failed to stop emulator: {exc}"

    def restart(self) -> tuple[bool, str, str]:
        self.stop()
        time.sleep(2)
        return self.start()


emulator_manager = EmulatorManager()
