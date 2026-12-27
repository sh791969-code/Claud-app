from __future__ import annotations

from pathlib import Path
from ..config import settings
from ..security.validation import log_audit, run_adb, validate_android_path, validate_package_name


def list_apps(include_system: bool = False) -> list[dict]:
    args = ["shell", "pm", "list", "packages", "-f"]
    if not include_system:
        args.append("-3")
    res = run_adb(args, timeout=15)
    if res.returncode != 0:
        return []

    apps: list[dict] = []
    for line in res.stdout.splitlines():
        if not line.startswith("package:") or "=" not in line:
            continue
        _, pkg = line.rsplit("=", 1)
        pkg = pkg.strip()
        if not pkg:
            continue
        ver = ""
        dump = run_adb(["shell", "dumpsys", "package", pkg], timeout=5)
        if dump.returncode == 0:
            for dl in dump.stdout.splitlines():
                if "versionName=" in dl:
                    ver = dl.split("versionName=", 1)[1].strip()
                    break
        apps.append(
            {
                "package_name": pkg,
                "app_name": pkg.split(".")[-1].replace("_", " ").title(),
                "version_name": ver,
                "is_system": line.startswith("package:/system") or line.startswith("package:/product"),
            }
        )
    apps.sort(key=lambda a: a["package_name"].lower())
    return apps


def install_apk_from_device(remote_apk_path: str) -> tuple[bool, str]:
    safe_path = validate_android_path(remote_apk_path)
    staged: Path = (settings.upload_staging_dir / "install_tmp.apk").resolve()
    try:
        pull = run_adb(["pull", safe_path, str(staged)], timeout=45)
        if pull.returncode != 0 or not staged.exists():
            return False, pull.stderr.strip() or "Failed to stage APK from cloud phone."
        res = run_adb(["install", "-r", str(staged)], timeout=90)
        ok = res.returncode == 0 and "Success" in res.stdout
        msg = "APK installed successfully." if ok else (res.stderr.strip() or res.stdout.strip() or "APK installation failed.")
        log_audit("apps", "INSTALL", safe_path, "OK" if ok else "FAILED", msg)
        return ok, msg
    finally:
        staged.unlink(missing_ok=True)


def uninstall_app(package_name: str) -> tuple[bool, str]:
    pkg = validate_package_name(package_name)
    res = run_adb(["uninstall", pkg], timeout=30)
    ok = res.returncode == 0 and "Success" in res.stdout
    msg = f"Uninstalled {pkg}." if ok else (res.stderr.strip() or res.stdout.strip())
    log_audit("apps", "UNINSTALL", pkg, "OK" if ok else "FAILED", msg)
    return ok, msg


def launch_app(package_name: str) -> tuple[bool, str]:
    pkg = validate_package_name(package_name)
    res = run_adb(["shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"], timeout=10)
    ok = res.returncode == 0
    log_audit("apps", "LAUNCH", pkg, "OK" if ok else "FAILED")
    return ok, f"Launched {pkg}." if ok else (res.stderr.strip() or "Failed to launch app.")


def force_stop_app(package_name: str) -> tuple[bool, str]:
    pkg = validate_package_name(package_name)
    res = run_adb(["shell", "am", "force-stop", pkg], timeout=10)
    ok = res.returncode == 0
    log_audit("apps", "FORCE_STOP", pkg, "OK" if ok else "FAILED")
    return ok, f"Force stopped {pkg}." if ok else res.stderr.strip()


def clear_app_data(package_name: str) -> tuple[bool, str]:
    pkg = validate_package_name(package_name)
    res = run_adb(["shell", "pm", "clear", pkg], timeout=15)
    ok = res.returncode == 0 and "Success" in res.stdout
    log_audit("apps", "CLEAR_DATA", pkg, "OK" if ok else "FAILED")
    return ok, f"Cleared data for {pkg}." if ok else (res.stderr.strip() or res.stdout.strip())
