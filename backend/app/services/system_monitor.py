from __future__ import annotations

from datetime import datetime, timezone
import psutil

from .emulator_manager import emulator_manager


def collect_metrics(root_active: bool) -> dict:
    vm = psutil.virtual_memory()
    disk = psutil.disk_usage("/")
    net = psutil.net_io_counters()
    adb_ok = emulator_manager.adb_connected()
    boot_ok = emulator_manager.is_boot_completed() if adb_ok else False

    return {
        "cpu_percent": round(psutil.cpu_percent(interval=0.1), 1),
        "ram_used_mb": int((vm.total - vm.available) / (1024 * 1024)),
        "ram_total_mb": int(vm.total / (1024 * 1024)),
        "ram_available_mb": int(vm.available / (1024 * 1024)),
        "disk_used_gb": round(disk.used / (1024 ** 3), 2),
        "disk_total_gb": round(disk.total / (1024 ** 3), 2),
        "disk_available_gb": round(disk.free / (1024 ** 3), 2),
        "network_rx_kb": int(net.bytes_recv / 1024),
        "network_tx_kb": int(net.bytes_sent / 1024),
        "emulator_status": "RUNNING" if boot_ok else ("BOOTING" if adb_ok else "STOPPED"),
        "boot_status": "BOOT_COMPLETED" if boot_ok else "NOT_BOOTED",
        "uptime_seconds": emulator_manager.uptime_seconds(),
        "root_status": "ACTIVE" if root_active else "INACTIVE",
        "timestamp": datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC"),
    }
