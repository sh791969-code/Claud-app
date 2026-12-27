"""
SN CLOUD PHONE — Virtualization Provider Abstraction & KVM Emulator Implementation.

Security rules enforced:
- All subprocess calls use argument lists with shell=False.
- Strict device_id regex validation prevents path traversal or flag injection.
- All AVD data stays confined inside AVD_BASE_DIR.
- Root status is verified via live `adb shell su -c id`, never simulated.
"""

from __future__ import annotations

import os
import re
import shutil
import subprocess
import time
from abc import ABC, abstractmethod
from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict, List, Optional, Tuple

DEVICE_ID_RE = re.compile(r"^[a-z0-9][a-z0-9\-]{2,48}$")
SAFE_KEY_MAP = {
    "BACK": "4",
    "HOME": "3",
    "APP_SWITCH": "187",
    "ROTATE": "26",
    "SYSRQ": "120",
    "EXPLORER": "64",
    "POWER": "26",
    "VOLUME_UP": "24",
    "VOLUME_DOWN": "25",
}


@dataclass
class HostCapacity:
    host_cpu_cores: int
    host_ram_total_mb: int
    host_ram_available_mb: int
    host_disk_total_gb: float
    host_disk_available_gb: float
    kvm_available: bool
    supported_android_versions: List[str] = field(
        default_factory=lambda: ["Android 12", "Android 13", "Android 14"]
    )
    supported_resolutions: List[str] = field(
        default_factory=lambda: ["720x1600", "1080x2400", "1440x3120"]
    )
    supported_densities: List[int] = field(
        default_factory=lambda: [320, 420, 480]
    )


@dataclass
class DeviceRuntimeStatus:
    status: str  # ONLINE | OFFLINE | STARTING | STOPPING | ERROR
    uptime_seconds: int = 0
    cpu_percent: float = 0.0
    ram_used_mb: int = 0
    network_status: str = "OFFLINE"
    root_verified: bool = False
    magisk_installed: bool = False
    error_detail: Optional[str] = None


class VirtualDeviceProvider(ABC):
    """Modular backend interface for independent virtual Android phones."""

    @abstractmethod
    def get_capacity(self) -> HostCapacity: ...

    @abstractmethod
    def provision_device(
        self,
        device_id: str,
        android_version: str,
        ram_mb: int,
        cpu_cores: int,
        storage_gb: int,
        resolution: str,
        density_dpi: int,
        root_enabled: bool,
    ) -> None: ...

    @abstractmethod
    def clone_device_disk(self, source_id: str, target_id: str) -> None: ...

    @abstractmethod
    def delete_device_disk(self, device_id: str) -> None: ...

    @abstractmethod
    def start_device(
        self,
        device_id: str,
        ram_mb: int,
        cpu_cores: int,
        resolution: str,
        density_dpi: int,
        root_enabled: bool,
        adb_port: int,
    ) -> None: ...

    @abstractmethod
    def stop_device(self, device_id: str, adb_port: int) -> None: ...

    @abstractmethod
    def restart_device(
        self,
        device_id: str,
        ram_mb: int,
        cpu_cores: int,
        resolution: str,
        density_dpi: int,
        root_enabled: bool,
        adb_port: int,
    ) -> None: ...

    @abstractmethod
    def get_runtime_status(self, device_id: str, adb_port: int) -> DeviceRuntimeStatus: ...

    @abstractmethod
    def verify_root(self, device_id: str, adb_port: int) -> Tuple[bool, bool, str]: ...

    @abstractmethod
    def send_input(
        self,
        adb_port: int,
        action: str,
        x: Optional[int] = None,
        y: Optional[int] = None,
        x2: Optional[int] = None,
        y2: Optional[int] = None,
        text: Optional[str] = None,
        key_code: Optional[str] = None,
    ) -> bool: ...


def _validate_device_id(device_id: str) -> str:
    if not DEVICE_ID_RE.match(device_id):
        raise ValueError(f"Invalid device identifier: {device_id}")
    return device_id


def _read_proc_meminfo() -> Tuple[int, int]:
    total_mb, avail_mb = 0, 0
    meminfo = Path("/proc/meminfo")
    if meminfo.exists():
        for line in meminfo.read_text(encoding="utf-8", errors="ignore").splitlines():
            if line.startswith("MemTotal:"):
                total_mb = int(line.split()[1]) // 1024
            elif line.startswith("MemAvailable:"):
                avail_mb = int(line.split()[1]) // 1024
    return total_mb, avail_mb


def _safe_child_dir(base: Path, device_id: str) -> Path:
    valid = _validate_device_id(device_id)
    target = (base / valid).resolve()
    base_resolved = base.resolve()
    if base_resolved not in target.parents:
        raise ValueError("Path escapes AVD_BASE_DIR")
    return target


class KvmEmulatorProvider(VirtualDeviceProvider):
    """Real multi-device Android Emulator provider backed by Linux KVM."""

    SYSTEM_IMAGES = {
        "Android 12": "system-images;android-31;google_apis;x86_64",
        "Android 13": "system-images;android-33;google_apis;x86_64",
        "Android 14": "system-images;android-34;google_apis;x86_64",
    }

    def __init__(self) -> None:
        self.avd_base = Path(os.environ.get("AVD_BASE_DIR", "/var/lib/sn-cloud-phone/avds"))
        self.avd_base.mkdir(parents=True, exist_ok=True)
        self.sdk_root = os.environ.get("ANDROID_SDK_ROOT", "/opt/android-sdk")
        self.adb_bin = os.environ.get("ADB_BIN", f"{self.sdk_root}/platform-tools/adb")
        self.emulator_bin = os.environ.get("EMULATOR_BIN", f"{self.sdk_root}/emulator/emulator")
        self.avdmanager_bin = os.environ.get(
            "AVDMANAGER_BIN", f"{self.sdk_root}/cmdline-tools/latest/bin/avdmanager"
        )
        self._procs: Dict[str, subprocess.Popen] = {}
        self._started_at: Dict[str, float] = {}

    def _serial(self, adb_port: int) -> str:
        return f"emulator-{adb_port}"

    def _run(self, args: List[str], timeout: int = 20) -> subprocess.CompletedProcess:
        return subprocess.run(
            args,
            shell=False,
            capture_output=True,
            text=True,
            timeout=timeout,
            check=False,
        )

    def get_capacity(self) -> HostCapacity:
        total_ram, avail_ram = _read_proc_meminfo()
        disk = shutil.disk_usage(self.avd_base)
        return HostCapacity(
            host_cpu_cores=os.cpu_count() or 0,
            host_ram_total_mb=total_ram,
            host_ram_available_mb=avail_ram,
            host_disk_total_gb=round(disk.total / (1024**3), 2),
            host_disk_available_gb=round(disk.free / (1024**3), 2),
            kvm_available=Path("/dev/kvm").exists(),
        )

    def provision_device(
        self,
        device_id: str,
        android_version: str,
        ram_mb: int,
        cpu_cores: int,
        storage_gb: int,
        resolution: str,
        density_dpi: int,
        root_enabled: bool,
    ) -> None:
        if not Path("/dev/kvm").exists():
            raise RuntimeError("KVM (/dev/kvm) is unavailable on this host.")
        package = self.SYSTEM_IMAGES.get(android_version)
        if not package:
            raise ValueError(f"Unsupported Android version: {android_version}")

        dev_dir = _safe_child_dir(self.avd_base, device_id)
        dev_dir.mkdir(parents=True, exist_ok=True)
        res = self._run(
            [
                self.avdmanager_bin,
                "create",
                "avd",
                "--force",
                "--name",
                device_id,
                "--package",
                package,
                "--path",
                str(dev_dir),
            ],
            timeout=60,
        )
        if res.returncode != 0:
            raise RuntimeError(res.stderr.strip() or "avdmanager failed to create virtual device")

        width, height = resolution.split("x")
        cfg_path = dev_dir / "config.ini"
        if cfg_path.exists():
            with cfg_path.open("a", encoding="utf-8") as fh:
                fh.write(
                    f"\nhw.ramSize={ram_mb}\n"
                    f"hw.cpu.ncore={cpu_cores}\n"
                    f"disk.dataPartition.size={storage_gb}G\n"
                    f"hw.lcd.width={width}\n"
                    f"hw.lcd.height={height}\n"
                    f"hw.lcd.density={density_dpi}\n"
                    f"hw.gpu.enabled=yes\n"
                    f"hw.gpu.mode=swiftshader_indirect\n"
                )

    def clone_device_disk(self, source_id: str, target_id: str) -> None:
        src = _safe_child_dir(self.avd_base, source_id)
        dst = _safe_child_dir(self.avd_base, target_id)
        if not src.exists():
            raise FileNotFoundError(f"Source device disk missing for {source_id}")
        if dst.exists():
            shutil.rmtree(dst)
        shutil.copytree(src, dst)

    def delete_device_disk(self, device_id: str) -> None:
        target = _safe_child_dir(self.avd_base, device_id)
        proc = self._procs.pop(device_id, None)
        if proc and proc.poll() is None:
            proc.terminate()
        self._started_at.pop(device_id, None)
        if target.exists():
            shutil.rmtree(target)

    def start_device(
        self,
        device_id: str,
        ram_mb: int,
        cpu_cores: int,
        resolution: str,
        density_dpi: int,
        root_enabled: bool,
        adb_port: int,
    ) -> None:
        if not Path("/dev/kvm").exists():
            raise RuntimeError("KVM (/dev/kvm) is unavailable on this host.")
        dev_dir = _safe_child_dir(self.avd_base, device_id)
        if not dev_dir.exists():
            raise FileNotFoundError("Virtual device disk does not exist.")
        if adb_port % 2 != 0 or not (5554 <= adb_port <= 5682):
            raise ValueError("Invalid emulator console port.")

        existing = self._procs.get(device_id)
        if existing and existing.poll() is None:
            return

        env = os.environ.copy()
        env["ANDROID_AVD_HOME"] = str(self.avd_base)
        cmd = [
            self.emulator_bin,
            "-avd",
            device_id,
            "-port",
            str(adb_port),
            "-no-window",
            "-no-audio",
            "-memory",
            str(ram_mb),
            "-cores",
            str(cpu_cores),
            "-gpu",
            "swiftshader_indirect",
            "-accel",
            "on",
            "-no-boot-anim",
        ]
        if root_enabled:
            cmd.append("-writable-system")

        proc = subprocess.Popen(
            cmd,
            env=env,
            shell=False,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.PIPE,
        )
        self._procs[device_id] = proc
        self._started_at[device_id] = time.time()

    def stop_device(self, device_id: str, adb_port: int) -> None:
        _validate_device_id(device_id)
        self._run([self.adb_bin, "-s", self._serial(adb_port), "emu", "kill"], timeout=10)
        proc = self._procs.pop(device_id, None)
        if proc and proc.poll() is None:
            proc.terminate()
        self._started_at.pop(device_id, None)

    def restart_device(
        self,
        device_id: str,
        ram_mb: int,
        cpu_cores: int,
        resolution: str,
        density_dpi: int,
        root_enabled: bool,
        adb_port: int,
    ) -> None:
        self.stop_device(device_id, adb_port)
        time.sleep(2)
        self.start_device(device_id, ram_mb, cpu_cores, resolution, density_dpi, root_enabled, adb_port)

    def get_runtime_status(self, device_id: str, adb_port: int) -> DeviceRuntimeStatus:
        proc = self._procs.get(device_id)
        if not proc:
            return DeviceRuntimeStatus(status="OFFLINE")
        if proc.poll() is not None:
            err = ""
            if proc.stderr:
                err = proc.stderr.read().decode("utf-8", errors="ignore")[-300:]
            return DeviceRuntimeStatus(status="ERROR", error_detail=err or "Emulator exited unexpectedly.")

        boot = self._run(
            [self.adb_bin, "-s", self._serial(adb_port), "shell", "getprop", "sys.boot_completed"],
            timeout=5,
        )
        if boot.returncode != 0 or boot.stdout.strip() != "1":
            return DeviceRuntimeStatus(status="STARTING")

        uptime = int(max(0, time.time() - self._started_at.get(device_id, time.time())))
        root_ok, magisk_ok, _ = self.verify_root(device_id, adb_port)
        return DeviceRuntimeStatus(
            status="ONLINE",
            uptime_seconds=uptime,
            network_status="NAT_READY",
            root_verified=root_ok,
            magisk_installed=magisk_ok,
        )

    def verify_root(self, device_id: str, adb_port: int) -> Tuple[bool, bool, str]:
        _validate_device_id(device_id)
        serial = self._serial(adb_port)
        id_res = self._run([self.adb_bin, "-s", serial, "shell", "su", "-c", "id"], timeout=6)
        raw_out = (id_res.stdout or id_res.stderr or "").strip()
        root_ok = id_res.returncode == 0 and "uid=0" in raw_out

        magisk_res = self._run(
            [self.adb_bin, "-s", serial, "shell", "which", "magisk"], timeout=5
        )
        magisk_ok = magisk_res.returncode == 0 and "magisk" in magisk_res.stdout
        return root_ok, magisk_ok, raw_out or "No su binary response"

    def send_input(
        self,
        adb_port: int,
        action: str,
        x: Optional[int] = None,
        y: Optional[int] = None,
        x2: Optional[int] = None,
        y2: Optional[int] = None,
        text: Optional[str] = None,
        key_code: Optional[str] = None,
    ) -> bool:
        serial = self._serial(adb_port)
        if action == "tap" and x is not None and y is not None:
            cmd = [self.adb_bin, "-s", serial, "shell", "input", "tap", str(int(x)), str(int(y))]
        elif action == "long_press" and x is not None and y is not None:
            cmd = [
                self.adb_bin, "-s", serial, "shell", "input", "swipe",
                str(int(x)), str(int(y)), str(int(x)), str(int(y)), "700",
            ]
        elif action == "swipe" and None not in (x, y, x2, y2):
            cmd = [
                self.adb_bin, "-s", serial, "shell", "input", "swipe",
                str(int(x)), str(int(y)), str(int(x2)), str(int(y2)), "260",
            ]
        elif action == "text" and text is not None:
            safe_text = text[:256].replace(" ", "%s")
            cmd = [self.adb_bin, "-s", serial, "shell", "input", "text", safe_text]
        elif action == "key" and key_code:
            code = SAFE_KEY_MAP.get(key_code.upper())
            if not code:
                return False
            cmd = [self.adb_bin, "-s", serial, "shell", "input", "keyevent", code]
        else:
            return False

        res = self._run(cmd, timeout=5)
        return res.returncode == 0
