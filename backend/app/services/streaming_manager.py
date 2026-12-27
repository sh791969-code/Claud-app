from __future__ import annotations

import secrets
from ..config import settings
from .emulator_manager import emulator_manager


class StreamingManager:
    def __init__(self) -> None:
        self._session_id: str | None = None

    def status(self) -> dict:
        emu_running = emulator_manager.adb_connected() and emulator_manager.is_boot_completed()
        configured = bool(settings.webrtc_stream_url or settings.webrtc_signaling_url)
        active = emu_running and configured and self._session_id is not None

        error = None
        if not emu_running:
            error = "Android 14 emulator is not booted."
        elif not configured:
            error = "Configure SN_WEBRTC_STREAM_URL in backend .env (WebRTC gateway such as go2rtc/scrcpy-web)."

        return {
            "session_id": self._session_id or "",
            "active": active,
            "stream_url": settings.webrtc_stream_url or None,
            "signaling_url": settings.webrtc_signaling_url or None,
            "protocol": "webrtc",
            "error": error,
        }

    def create_session(self) -> dict:
        self._session_id = secrets.token_urlsafe(16)
        return self.status()


streaming_manager = StreamingManager()
