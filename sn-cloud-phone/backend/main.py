"""
SN CLOUD PHONE — Multi-Device FastAPI Backend.

Environment variables required (never hardcode credentials):
- SN_OWNER_USERNAME: Owner login username
- SN_OWNER_PASSWORD_HASH: scrypt hash formatted as salt_hex:hash_hex
- SN_SESSION_SECRET: 32+ char random HMAC signing secret
- SN_ALLOWED_ORIGINS: comma-separated HTTPS origins (no wildcard '*')
- SN_DB_PATH: SQLite path (default: ./sn_cloud_phone.db)
- SN_STREAM_BASE_URL: optional HTTPS WebRTC stream base URL (e.g. https://stream.example.com)
"""

from __future__ import annotations

import hashlib
import hmac
import os
import secrets
import sqlite3
import time
import uuid
from collections import defaultdict
from contextlib import contextmanager
from typing import Dict, List, Optional

from fastapi import Depends, FastAPI, Header, HTTPException, Request, status
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from virtualization.provider import KvmEmulatorProvider, VirtualDeviceProvider

APP_NAME = "SN CLOUD PHONE API"
DB_PATH = os.environ.get("SN_DB_PATH", "sn_cloud_phone.db")
OWNER_USER = os.environ.get("SN_OWNER_USERNAME", "admin")
OWNER_PASS_HASH = os.environ.get("SN_OWNER_PASSWORD_HASH", "")
SESSION_SECRET = os.environ.get("SN_SESSION_SECRET") or secrets.token_hex(32)
STREAM_BASE_URL = os.environ.get("SN_STREAM_BASE_URL", "").rstrip("/")
ALLOWED_ORIGINS = [
    o.strip() for o in os.environ.get("SN_ALLOWED_ORIGINS", "").split(",") if o.strip()
]

app = FastAPI(title=APP_NAME, version="2.0.0")
if ALLOWED_ORIGINS:
    app.add_middleware(
        CORSMiddleware,
        allow_origins=ALLOWED_ORIGINS,
        allow_credentials=True,
        allow_methods=["GET", "POST", "DELETE"],
        allow_headers=["Authorization", "Content-Type"],
    )

provider: VirtualDeviceProvider = KvmEmulatorProvider()
_revoked_tokens: set[str] = set()
_login_attempts: Dict[str, List[float]] = defaultdict(list)


@contextmanager
def db_conn():
    conn = sqlite3.connect(DB_PATH, check_same_thread=False)
    conn.row_factory = sqlite3.Row
    try:
        yield conn
        conn.commit()
    finally:
        conn.close()


def init_db() -> None:
    with db_conn() as conn:
        conn.execute(
            """
            CREATE TABLE IF NOT EXISTS virtual_phones (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                android_version TEXT NOT NULL,
                ram_mb INTEGER NOT NULL,
                cpu_cores INTEGER NOT NULL,
                storage_gb INTEGER NOT NULL,
                resolution TEXT NOT NULL,
                density_dpi INTEGER NOT NULL,
                root_enabled INTEGER NOT NULL,
                magisk_enabled INTEGER NOT NULL,
                wallpaper_key TEXT NOT NULL,
                adb_port INTEGER UNIQUE NOT NULL,
                created_at INTEGER NOT NULL
            )
            """
        )


init_db()


def _verify_password(password: str) -> bool:
    if not OWNER_PASS_HASH or ":" not in OWNER_PASS_HASH:
        return False
    salt_hex, expected_hex = OWNER_PASS_HASH.split(":", 1)
    salt = bytes.fromhex(salt_hex)
    derived = hashlib.scrypt(password.encode("utf-8"), salt=salt, n=2**14, r=8, p=1)
    return hmac.compare_digest(derived.hex(), expected_hex)


def _issue_token(username: str) -> str:
    exp = int(time.time()) + 8 * 3600
    nonce = secrets.token_hex(8)
    payload = f"{username}.{exp}.{nonce}"
    sig = hmac.new(SESSION_SECRET.encode("utf-8"), payload.encode("utf-8"), hashlib.sha256).hexdigest()
    return f"{payload}.{sig}"


def _verify_token(token: str) -> str:
    if token in _revoked_tokens:
        raise HTTPException(status_code=401, detail="Session revoked")
    parts = token.split(".")
    if len(parts) != 4:
        raise HTTPException(status_code=401, detail="Invalid token format")
    username, exp_s, nonce, sig = parts
    payload = f"{username}.{exp_s}.{nonce}"
    expected = hmac.new(SESSION_SECRET.encode("utf-8"), payload.encode("utf-8"), hashlib.sha256).hexdigest()
    if not hmac.compare_digest(sig, expected):
        raise HTTPException(status_code=401, detail="Invalid token signature")
    if int(exp_s) < int(time.time()):
        raise HTTPException(status_code=401, detail="Token expired")
    return username


def require_owner(authorization: Optional[str] = Header(default=None)) -> str:
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Missing bearer token")
    token = authorization.removeprefix("Bearer ").strip()
    return _verify_token(token)


def _next_adb_port(conn: sqlite3.Connection) -> int:
    used = {row["adb_port"] for row in conn.execute("SELECT adb_port FROM virtual_phones")}
    for port in range(5554, 5684, 2):
        if port not in used:
            return port
    raise HTTPException(status_code=409, detail="No emulator console ports available")


def _serialize_device(row: sqlite3.Row) -> dict:
    rt = provider.get_runtime_status(row["id"], row["adb_port"])
    stream_url = f"{STREAM_BASE_URL}/{row['id']}" if (STREAM_BASE_URL and rt.status == "ONLINE") else None
    return {
        "id": row["id"],
        "name": row["name"],
        "android_version": row["android_version"],
        "status": rt.status,
        "ram_mb": row["ram_mb"],
        "cpu_cores": row["cpu_cores"],
        "storage_gb": row["storage_gb"],
        "resolution": row["resolution"],
        "density_dpi": row["density_dpi"],
        "root_enabled": bool(row["root_enabled"]),
        "magisk_enabled": bool(row["magisk_enabled"]),
        "root_verified": rt.root_verified,
        "magisk_installed": rt.magisk_installed,
        "wallpaper_key": row["wallpaper_key"],
        "uptime_seconds": rt.uptime_seconds,
        "cpu_percent": rt.cpu_percent,
        "ram_used_mb": rt.ram_used_mb,
        "network_status": rt.network_status,
        "stream_url": stream_url,
        "error_detail": rt.error_detail,
    }


def _get_row_or_404(conn: sqlite3.Connection, device_id: str) -> sqlite3.Row:
    row = conn.execute("SELECT * FROM virtual_phones WHERE id = ?", (device_id,)).fetchone()
    if not row:
        raise HTTPException(status_code=404, detail="Virtual phone not found")
    return row


class LoginRequest(BaseModel):
    username: str = Field(min_length=1, max_length=64)
    password: str = Field(min_length=1, max_length=128)


class CreateDeviceRequest(BaseModel):
    name: str = Field(min_length=1, max_length=64)
    android_version: str = Field(pattern=r"^Android (12|13|14)$")
    ram_mb: int = Field(ge=2048, le=16384)
    cpu_cores: int = Field(ge=1, le=16)
    storage_gb: int = Field(ge=16, le=256)
    resolution: str = Field(pattern=r"^\d{3,4}x\d{3,4}$")
    density_dpi: int = Field(ge=240, le=640)
    root_enabled: bool = False
    magisk_enabled: bool = False
    wallpaper_key: str = Field(default="ocean_dark", pattern=r"^[a-z0-9_]{2,32}$")


class NameRequest(BaseModel):
    name: str = Field(min_length=1, max_length=64)


class InputRequest(BaseModel):
    action: str = Field(pattern=r"^(tap|long_press|swipe|text|key)$")
    x: Optional[int] = None
    y: Optional[int] = None
    x2: Optional[int] = None
    y2: Optional[int] = None
    text: Optional[str] = Field(default=None, max_length=256)
    key_code: Optional[str] = Field(default=None, max_length=32)


@app.get("/api/health")
def health():
    cap = provider.get_capacity()
    return {"ok": True, "kvm_available": cap.kvm_available}


@app.post("/api/auth/login")
def login(body: LoginRequest, request: Request):
    client_ip = request.client.host if request.client else "unknown"
    now = time.time()
    recent = [t for t in _login_attempts[client_ip] if now - t < 60.0]
    if len(recent) >= 10:
        raise HTTPException(status_code=429, detail="Too many login attempts. Wait 60 seconds.")
    _login_attempts[client_ip] = recent + [now]

    if not OWNER_PASS_HASH:
        raise HTTPException(status_code=503, detail="Server SN_OWNER_PASSWORD_HASH is not configured.")
    if not hmac.compare_digest(body.username.strip(), OWNER_USER) or not _verify_password(body.password):
        raise HTTPException(status_code=401, detail="Invalid owner credentials")
    return {"access_token": _issue_token(OWNER_USER), "username": OWNER_USER}


@app.post("/api/auth/logout")
def logout(authorization: Optional[str] = Header(default=None), _: str = Depends(require_owner)):
    if authorization and authorization.startswith("Bearer "):
        _revoked_tokens.add(authorization.removeprefix("Bearer ").strip())
    return {"ok": True}


@app.get("/api/provider/capacity")
def capacity(_: str = Depends(require_owner)):
    cap = provider.get_capacity()
    return {
        "host_cpu_cores": cap.host_cpu_cores,
        "host_ram_total_mb": cap.host_ram_total_mb,
        "host_ram_available_mb": cap.host_ram_available_mb,
        "host_disk_total_gb": cap.host_disk_total_gb,
        "host_disk_available_gb": cap.host_disk_available_gb,
        "kvm_available": cap.kvm_available,
        "supported_android_versions": cap.supported_android_versions,
        "supported_resolutions": cap.supported_resolutions,
        "supported_densities": cap.supported_densities,
    }


@app.get("/api/devices")
def list_devices(_: str = Depends(require_owner)):
    with db_conn() as conn:
        rows = conn.execute("SELECT * FROM virtual_phones ORDER BY created_at DESC").fetchall()
    return {"devices": [_serialize_device(r) for r in rows]}


@app.post("/api/devices", status_code=status.HTTP_201_CREATED)
def create_device(body: CreateDeviceRequest, _: str = Depends(require_owner)):
    device_id = f"sn-{uuid.uuid4().hex[:10]}"
    try:
        provider.provision_device(
            device_id=device_id,
            android_version=body.android_version,
            ram_mb=body.ram_mb,
            cpu_cores=body.cpu_cores,
            storage_gb=body.storage_gb,
            resolution=body.resolution,
            density_dpi=body.density_dpi,
            root_enabled=body.root_enabled,
        )
    except Exception as exc:
        raise HTTPException(status_code=500, detail=str(exc))

    with db_conn() as conn:
        port = _next_adb_port(conn)
        conn.execute(
            """
            INSERT INTO virtual_phones (
                id, name, android_version, ram_mb, cpu_cores, storage_gb,
                resolution, density_dpi, root_enabled, magisk_enabled,
                wallpaper_key, adb_port, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                device_id, body.name.strip(), body.android_version, body.ram_mb,
                body.cpu_cores, body.storage_gb, body.resolution, body.density_dpi,
                int(body.root_enabled), int(body.magisk_enabled),
                body.wallpaper_key, port, int(time.time()),
            ),
        )
        row = _get_row_or_404(conn, device_id)
    return {"device": _serialize_device(row)}


@app.delete("/api/devices/{device_id}")
def delete_device(device_id: str, _: str = Depends(require_owner)):
    with db_conn() as conn:
        row = _get_row_or_404(conn, device_id)
        provider.stop_device(row["id"], row["adb_port"])
        provider.delete_device_disk(row["id"])
        conn.execute("DELETE FROM virtual_phones WHERE id = ?", (device_id,))
    return {"message": f"Deleted {row['name']}."}


@app.post("/api/devices/{device_id}/start")
def start_device(device_id: str, _: str = Depends(require_owner)):
    with db_conn() as conn:
        row = _get_row_or_404(conn, device_id)
    try:
        provider.start_device(
            row["id"], row["ram_mb"], row["cpu_cores"],
            row["resolution"], row["density_dpi"], bool(row["root_enabled"]), row["adb_port"],
        )
    except Exception as exc:
        raise HTTPException(status_code=500, detail=str(exc))
    return {"message": f"Starting {row['name']}."}


@app.post("/api/devices/{device_id}/stop")
def stop_device(device_id: str, _: str = Depends(require_owner)):
    with db_conn() as conn:
        row = _get_row_or_404(conn, device_id)
    provider.stop_device(row["id"], row["adb_port"])
    return {"message": f"Stopped {row['name']}."}


@app.post("/api/devices/{device_id}/restart")
def restart_device(device_id: str, _: str = Depends(require_owner)):
    with db_conn() as conn:
        row = _get_row_or_404(conn, device_id)
    try:
        provider.restart_device(
            row["id"], row["ram_mb"], row["cpu_cores"],
            row["resolution"], row["density_dpi"], bool(row["root_enabled"]), row["adb_port"],
        )
    except Exception as exc:
        raise HTTPException(status_code=500, detail=str(exc))
    return {"message": f"Restarting {row['name']}."}


@app.post("/api/devices/{device_id}/rename")
def rename_device(device_id: str, body: NameRequest, _: str = Depends(require_owner)):
    with db_conn() as conn:
        _get_row_or_404(conn, device_id)
        conn.execute("UPDATE virtual_phones SET name = ? WHERE id = ?", (body.name.strip(), device_id))
    return {"message": f"Renamed to {body.name.strip()}."}


@app.post("/api/devices/{device_id}/clone")
def clone_device(device_id: str, body: NameRequest, _: str = Depends(require_owner)):
    new_id = f"sn-{uuid.uuid4().hex[:10]}"
    with db_conn() as conn:
        src = _get_row_or_404(conn, device_id)
        try:
            provider.clone_device_disk(src["id"], new_id)
        except Exception as exc:
            raise HTTPException(status_code=500, detail=str(exc))
        port = _next_adb_port(conn)
        conn.execute(
            """
            INSERT INTO virtual_phones (
                id, name, android_version, ram_mb, cpu_cores, storage_gb,
                resolution, density_dpi, root_enabled, magisk_enabled,
                wallpaper_key, adb_port, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                new_id, body.name.strip(), src["android_version"], src["ram_mb"],
                src["cpu_cores"], src["storage_gb"], src["resolution"], src["density_dpi"],
                src["root_enabled"], src["magisk_enabled"],
                src["wallpaper_key"], port, int(time.time()),
            ),
        )
        new_row = _get_row_or_404(conn, new_id)
    return {"device": _serialize_device(new_row)}


@app.get("/api/devices/{device_id}/root/verify")
def verify_root(device_id: str, _: str = Depends(require_owner)):
    with db_conn() as conn:
        row = _get_row_or_404(conn, device_id)
    verified, magisk, raw = provider.verify_root(row["id"], row["adb_port"])
    return {"verified": verified, "magisk_installed": magisk, "raw_output": raw}


@app.post("/api/devices/{device_id}/input")
def send_input(device_id: str, body: InputRequest, _: str = Depends(require_owner)):
    with db_conn() as conn:
        row = _get_row_or_404(conn, device_id)
    ok = provider.send_input(
        adb_port=row["adb_port"],
        action=body.action,
        x=body.x,
        y=body.y,
        x2=body.x2,
        y2=body.y2,
        text=body.text,
        key_code=body.key_code,
    )
    return {"ok": ok}
