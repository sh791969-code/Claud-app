from __future__ import annotations

import hashlib
import hmac
import re
import subprocess
from pathlib import PurePosixPath
from fastapi import HTTPException, status

from ..config import settings
from ..database import AuditLogRecord, SessionLocal, utc_now

PACKAGE_RE = re.compile(r"^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z0-9_]+)+$")
RESOLUTION_RE = re.compile(r"^([3-9]\d{2}|[1-3]\d{3})x([3-9]\d{2}|[1-4]\d{3})$")
ALLOWED_KEYEVENTS = {
    "BACK": "4",
    "HOME": "3",
    "RECENTS": "187",
    "POWER": "26",
    "VOLUME_UP": "24",
    "VOLUME_DOWN": "25",
}


def validate_package_name(package_name: str) -> str:
    cleaned = package_name.strip()
    if not PACKAGE_RE.match(cleaned):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Invalid Android package name.",
        )
    return cleaned


def validate_android_path(raw_path: str) -> str:
    cleaned = raw_path.strip() or settings.allowed_android_root
    if "\x00" in cleaned or "\\" in cleaned:
        raise HTTPException(status_code=400, detail="Invalid path characters.")
    norm = str(PurePosixPath("/", cleaned))
    base = settings.allowed_android_root.rstrip("/")
    if norm != base and not norm.startswith(base + "/"):
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail=f"Path must stay inside {base}.",
        )
    return norm


def sanitize_filename(name: str) -> str:
    base = PurePosixPath(name.replace("\\", "/")).name.strip()
    if not base or base in (".", ".."):
        raise HTTPException(status_code=400, detail="Invalid filename.")
    cleaned = re.sub(r"[^a-zA-Z0-9._\- ]+", "_", base)
    return cleaned[:180]


def validate_resolution(value: str) -> str:
    cleaned = value.strip().lower()
    if not RESOLUTION_RE.match(cleaned):
        raise HTTPException(status_code=400, detail="Invalid resolution format (use WxH, e.g., 1080x2400).")
    return cleaned


def run_adb(args: list[str], timeout: int = 15) -> subprocess.CompletedProcess[str]:
    """Run ADB strictly without a shell against the private loopback emulator serial."""
    cmd = ["adb", "-s", settings.adb_serial, *args]
    return subprocess.run(cmd, capture_output=True, text=True, timeout=timeout, shell=False)


def log_audit(category: str, action: str, target: str, status_text: str, detail: str = "") -> None:
    try:
        with SessionLocal() as db:
            db.add(
                AuditLogRecord(
                    timestamp=utc_now(),
                    category=category,
                    action=action,
                    target=target[:255],
                    status=status_text[:32],
                    detail=detail[:1024],
                )
            )
            db.commit()
    except Exception:
        pass


def verify_password(plain: str, stored_hash: str) -> bool:
    """Verify scrypt password hash formatted as `scrypt$salt_hex$hash_hex`."""
    if not stored_hash or not plain:
        return False
    parts = stored_hash.split("$")
    if len(parts) != 3 or parts[0] != "scrypt":
        return False
    try:
        salt = bytes.fromhex(parts[1])
        expected = bytes.fromhex(parts[2])
        actual = hashlib.scrypt(plain.encode("utf-8"), salt=salt, n=2**14, r=8, p=1)
        return hmac.compare_digest(actual, expected)
    except Exception:
        return False


def hash_password(plain: str) -> str:
    import secrets
    salt = secrets.token_bytes(16)
    digest = hashlib.scrypt(plain.encode("utf-8"), salt=salt, n=2**14, r=8, p=1)
    return f"scrypt${salt.hex()}${digest.hex()}"
