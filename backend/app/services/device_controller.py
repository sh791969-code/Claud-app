from __future__ import annotations

import re
from datetime import datetime, timezone
from pathlib import Path
from fastapi import HTTPException

from ..config import settings
from ..security.validation import ALLOWED_KEYEVENTS, log_audit, run_adb


class DeviceController:
    def send_input(
        self,
        action: str,
        x: int | None = None,
        y: int | None = None,
        x2: int | None = None,
        y2: int | None = None,
        duration_ms: int | None = None,
        text: str | None = None,
        key_code: str | None = None,
    ) -> tuple[bool, str]:
        act = action.lower().strip()
        if act in ("tap", "double_tap"):
            if x is None or y is None:
                raise HTTPException(status_code=400, detail="Coordinates required for tap.")
            res = run_adb(["shell", "input", "tap", str(max(0, x)), str(max(0, y))])
            if act == "double_tap":
                run_adb(["shell", "input", "tap", str(max(0, x)), str(max(0, y))])
            return res.returncode == 0, "Tap sent" if res.returncode == 0 else res.stderr.strip()

        if act == "long_press":
            if x is None or y is None:
                raise HTTPException(status_code=400, detail="Coordinates required for long press.")
            ms = max(300, min(int(duration_ms or 700), 3000))
            res = run_adb(["shell", "input", "swipe", str(x), str(y), str(x), str(y), str(ms)])
            return res.returncode == 0, "Long press sent" if res.returncode == 0 else res.stderr.strip()

        if act in ("swipe", "scroll", "drag"):
            if None in (x, y, x2, y2):
                raise HTTPException(status_code=400, detail="Start and end coordinates required for swipe.")
            ms = max(80, min(int(duration_ms or 280), 3000))
            res = run_adb(["shell", "input", "swipe", str(x), str(y), str(x2), str(y2), str(ms)])
            return res.returncode == 0, "Swipe sent" if res.returncode == 0 else res.stderr.strip()

        if act == "keyevent":
            code = ALLOWED_KEYEVENTS.get((key_code or "").upper())
            if code is None:
                raise HTTPException(status_code=400, detail="Unsupported keyevent.")
            res = run_adb(["shell", "input", "keyevent", code])
            return res.returncode == 0, f"Key {key_code} sent" if res.returncode == 0 else res.stderr.strip()

        if act == "text":
            if not text:
                raise HTTPException(status_code=400, detail="Text required.")
            # Escape spaces for adb shell input text while keeping shell=False safety
            safe = re.sub(r"[^a-zA-Z0-9 .,?!@#:/_\-+=]", "", text[:256]).replace(" ", "%s")
            res = run_adb(["shell", "input", "text", safe])
            return res.returncode == 0, "Text sent" if res.returncode == 0 else res.stderr.strip()

        raise HTTPException(status_code=400, detail=f"Unsupported input action: {action}")

    def rotate(self, orientation: str) -> tuple[bool, str]:
        mode = orientation.strip().lower()
        val = "1" if mode == "landscape" else "0"
        run_adb(["shell", "settings", "put", "system", "accelerometer_rotation", "0"])
        res = run_adb(["shell", "settings", "put", "system", "user_rotation", val])
        log_audit("device", "ROTATE", mode, "OK" if res.returncode == 0 else "FAILED")
        return res.returncode == 0, f"Orientation set to {mode}." if res.returncode == 0 else res.stderr.strip()

    def screenshot(self) -> tuple[bool, str]:
        ts = datetime.now(timezone.utc).strftime("%Y%m%d_%H%M%S")
        remote = f"/sdcard/Pictures/sn_shot_{ts}.png"
        run_adb(["shell", "mkdir", "-p", "/sdcard/Pictures"])
        res = run_adb(["shell", "screencap", "-p", remote], timeout=15)
        ok = res.returncode == 0
        log_audit("device", "SCREENSHOT", remote, "OK" if ok else "FAILED")
        return ok, f"Screenshot saved to {remote}" if ok else res.stderr.strip()


device_controller = DeviceController()
