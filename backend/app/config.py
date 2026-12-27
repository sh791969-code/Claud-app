from __future__ import annotations

import os
import secrets
from pathlib import Path
from pydantic import BaseModel


class Settings(BaseModel):
    app_name: str = "SN CLOUD PHONE API"
    device_name: str = os.getenv("SN_DEVICE_NAME", "SN Pixel Cloud")
    android_version: str = os.getenv("SN_ANDROID_VERSION", "Android 14")
    avd_name: str = os.getenv("SN_AVD_NAME", "sn_pixel_cloud_api34")
    adb_serial: str = os.getenv("SN_ADB_SERIAL", "emulator-5554")
    android_sdk_root: str = os.getenv("ANDROID_SDK_ROOT", "/opt/android-sdk")
    database_url: str = os.getenv("SN_DATABASE_URL", "sqlite:///./sn_cloud_phone.db")

    # Owner credentials (must be provided via VPS environment variables — never hardcoded!)
    owner_username: str = os.getenv("SN_OWNER_USERNAME", "owner")
    owner_password_hash: str = os.getenv("SN_OWNER_PASSWORD_HASH", "")
    session_secret: str = os.getenv("SN_SESSION_SECRET") or secrets.token_hex(32)
    session_ttl_seconds: int = int(os.getenv("SN_SESSION_TTL_SECONDS", "28800"))

    # Network / security
    allowed_origins: list[str] = [
        o.strip() for o in os.getenv("SN_ALLOWED_ORIGINS", "https://localhost").split(",") if o.strip()
    ]
    rate_limit_login_per_min: int = int(os.getenv("SN_LOGIN_RATE_LIMIT", "10"))

    # Streaming (WebRTC gateway e.g. scrcpy-web / go2rtc / Janus / custom WSS)
    webrtc_stream_url: str = os.getenv("SN_WEBRTC_STREAM_URL", "")
    webrtc_signaling_url: str = os.getenv("SN_WEBRTC_SIGNALING_URL", "")

    # File transfer confinement
    allowed_android_root: str = "/sdcard"
    upload_staging_dir: Path = Path(os.getenv("SN_STAGING_DIR", "/tmp/sn_cloud_uploads"))
    max_upload_bytes: int = int(os.getenv("SN_MAX_UPLOAD_BYTES", str(250 * 1024 * 1024)))

    # Emulator allocation defaults
    default_ram_mb: int = int(os.getenv("SN_RAM_MB", "4096"))
    default_cpu_cores: int = int(os.getenv("SN_CPU_CORES", "4"))
    default_storage_gb: int = int(os.getenv("SN_STORAGE_GB", "32"))
    default_resolution: str = os.getenv("SN_RESOLUTION", "1080x2400")
    default_density_dpi: int = int(os.getenv("SN_DENSITY_DPI", "420"))


settings = Settings()
settings.upload_staging_dir.mkdir(parents=True, exist_ok=True)
