from __future__ import annotations

from datetime import datetime, timezone

from ..database import AuditLogRecord, RootPermissionRecord, SessionLocal, utc_now
from ..security.validation import log_audit, run_adb, validate_package_name


class RootManager:
    def __init__(self) -> None:
        self._last_verified_at: str | None = None
        self._last_output: str | None = None

    def check_su_available(self) -> bool:
        try:
            res = run_adb(["shell", "which", "su"], timeout=6)
            return res.returncode == 0 and bool(res.stdout.strip())
        except Exception:
            return False

    def check_magisk_installed(self) -> bool:
        try:
            res = run_adb(["shell", "magisk", "-v"], timeout=6)
            if res.returncode == 0 and res.stdout.strip():
                return True
            pkg = run_adb(["shell", "pm", "path", "com.topjohnwu.magisk"], timeout=6)
            return pkg.returncode == 0 and "package:" in pkg.stdout
        except Exception:
            return False

    def verify_root(self) -> dict:
        checked_at = datetime.now(timezone.utc).isoformat()
        command = "adb shell su -c id"
        try:
            res = run_adb(["shell", "su", "-c", "id"], timeout=8)
            raw = (res.stdout or res.stderr or "").strip()
            verified = res.returncode == 0 and "uid=0(root)" in raw
        except Exception as exc:
            raw = f"ADB verification failed: {exc}"
            verified = False

        self._last_verified_at = checked_at
        self._last_output = raw or "(empty output)"
        log_audit("root", "VERIFY", "su", "VERIFIED" if verified else "INACTIVE", self._last_output)
        return {
            "verified": verified,
            "raw_output": self._last_output,
            "command": command,
            "checked_at": checked_at,
        }

    def get_status(self) -> dict:
        su_ok = self.check_su_available()
        magisk_ok = self.check_magisk_installed()
        verify = self.verify_root() if su_ok else {
            "verified": False,
            "raw_output": "su binary not available",
            "checked_at": self._last_verified_at,
        }
        active = bool(verify["verified"])
        return {
            "root_active": active,
            "magisk_installed": magisk_ok,
            "su_available": su_ok,
            "root_access_granted": active,
            "last_verified_at": verify.get("checked_at") or self._last_verified_at,
            "raw_output": verify.get("raw_output") or self._last_output,
        }

    def list_permissions_and_logs(self) -> dict:
        with SessionLocal() as db:
            perms = db.query(RootPermissionRecord).order_by(RootPermissionRecord.package_name.asc()).all()
            logs = (
                db.query(AuditLogRecord)
                .filter(AuditLogRecord.category == "root")
                .order_by(AuditLogRecord.id.desc())
                .limit(50)
                .all()
            )
            return {
                "permissions": [
                    {
                        "package_name": p.package_name,
                        "app_name": p.app_name,
                        "granted": p.granted,
                        "updated_at": p.updated_at.isoformat(),
                    }
                    for p in perms
                ],
                "logs": [
                    {
                        "id": str(l.id),
                        "timestamp": l.timestamp.isoformat(),
                        "action": l.action,
                        "target": l.target,
                        "status": l.status,
                        "detail": l.detail,
                    }
                    for l in logs
                ],
            }

    def set_permission(self, package_name: str, grant: bool) -> tuple[bool, str]:
        pkg = validate_package_name(package_name)
        with SessionLocal() as db:
            rec = db.get(RootPermissionRecord, pkg)
            if rec is None:
                rec = RootPermissionRecord(
                    package_name=pkg,
                    app_name=pkg,
                    granted=grant,
                    updated_at=utc_now(),
                )
                db.add(rec)
            else:
                rec.granted = grant
                rec.updated_at = utc_now()
            db.commit()
        action = "GRANT" if grant else "REVOKE"
        log_audit("root", action, pkg, "OK", f"Policy updated to {'GRANTED' if grant else 'DENIED'}")
        return True, f"Root permission {'granted' if grant else 'revoked'} for {pkg}."


root_manager = RootManager()
