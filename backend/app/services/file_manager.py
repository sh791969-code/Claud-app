from __future__ import annotations

from pathlib import Path, PurePosixPath
from fastapi import HTTPException

from ..config import settings
from ..security.validation import log_audit, run_adb, sanitize_filename, validate_android_path


def list_directory(raw_path: str) -> list[dict]:
    safe_dir = validate_android_path(raw_path)
    res = run_adb(["shell", "ls", "-la", safe_dir], timeout=12)
    if res.returncode != 0:
        raise HTTPException(status_code=400, detail=res.stderr.strip() or "Failed to list directory.")

    entries: list[dict] = []
    for line in res.stdout.splitlines():
        parts = line.split(None, 7)
        if len(parts) < 8:
            continue
        perms = parts[0]
        if perms.startswith("total"):
            continue
        name = parts[7]
        if name in (".", ".."):
            continue
        is_dir = perms.startswith("d")
        try:
            size = int(parts[4]) if not is_dir else 0
        except ValueError:
            size = 0
        modified = f"{parts[5]} {parts[6]}"
        entries.append(
            {
                "name": name,
                "path": str(PurePosixPath(safe_dir, name)),
                "is_directory": is_dir,
                "size_bytes": size,
                "modified_at": modified,
            }
        )
    entries.sort(key=lambda e: (not e["is_directory"], e["name"].lower()))
    return entries


def push_file(target_dir: str, file_name: str, data: bytes) -> tuple[bool, str]:
    if len(data) > settings.max_upload_bytes:
        raise HTTPException(status_code=413, detail="File exceeds maximum upload limit.")
    safe_dir = validate_android_path(target_dir)
    clean_name = sanitize_filename(file_name)
    staged: Path = (settings.upload_staging_dir / clean_name).resolve()
    if not str(staged).startswith(str(settings.upload_staging_dir.resolve()) + "/"):
        raise HTTPException(status_code=403, detail="Invalid upload staging path.")

    try:
        staged.write_bytes(data)
        remote_target = str(PurePosixPath(safe_dir, clean_name))
        res = run_adb(["push", str(staged), remote_target], timeout=45)
        ok = res.returncode == 0
        log_audit("files", "UPLOAD", remote_target, "OK" if ok else "FAILED", f"bytes={len(data)}")
        return ok, f"Uploaded {clean_name} to {safe_dir}." if ok else (res.stderr.strip() or "ADB push failed.")
    finally:
        if staged.exists():
            staged.unlink(missing_ok=True)


def pull_file(remote_path: str) -> tuple[str, bytes]:
    safe_path = validate_android_path(remote_path)
    clean_name = sanitize_filename(PurePosixPath(safe_path).name)
    staged: Path = (settings.upload_staging_dir / f"dl_{clean_name}").resolve()
    try:
        res = run_adb(["pull", safe_path, str(staged)], timeout=45)
        if res.returncode != 0 or not staged.exists():
            raise HTTPException(status_code=404, detail=res.stderr.strip() or "File not found on Android device.")
        data = staged.read_bytes()
        log_audit("files", "DOWNLOAD", safe_path, "OK", f"bytes={len(data)}")
        return clean_name, data
    finally:
        if staged.exists():
            staged.unlink(missing_ok=True)


def make_folder(parent_path: str, name: str) -> tuple[bool, str]:
    safe_parent = validate_android_path(parent_path)
    clean_name = sanitize_filename(name)
    remote = str(PurePosixPath(safe_parent, clean_name))
    res = run_adb(["shell", "mkdir", "-p", remote], timeout=10)
    ok = res.returncode == 0
    log_audit("files", "MKDIR", remote, "OK" if ok else "FAILED")
    return ok, f"Created folder {remote}." if ok else res.stderr.strip()


def rename_entry(raw_path: str, new_name: str) -> tuple[bool, str]:
    safe_path = validate_android_path(raw_path)
    clean_new = sanitize_filename(new_name)
    dest = str(PurePosixPath(PurePosixPath(safe_path).parent, clean_new))
    res = run_adb(["shell", "mv", safe_path, dest], timeout=10)
    ok = res.returncode == 0
    log_audit("files", "RENAME", f"{safe_path} -> {dest}", "OK" if ok else "FAILED")
    return ok, f"Renamed to {clean_new}." if ok else res.stderr.strip()


def delete_entry(raw_path: str) -> tuple[bool, str]:
    safe_path = validate_android_path(raw_path)
    if safe_path == settings.allowed_android_root:
        raise HTTPException(status_code=403, detail="Cannot delete root /sdcard directory.")
    res = run_adb(["shell", "rm", "-rf", safe_path], timeout=15)
    ok = res.returncode == 0
    log_audit("files", "DELETE", safe_path, "OK" if ok else "FAILED")
    return ok, f"Deleted {safe_path}." if ok else res.stderr.strip()
