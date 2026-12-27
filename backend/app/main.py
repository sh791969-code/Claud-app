from __future__ import annotations

from fastapi import Depends, FastAPI, File, HTTPException, Query, UploadFile
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import Response
from pydantic import BaseModel

from .auth.authentication import require_owner, router as auth_router
from .config import settings
from .database import DeviceConfigRecord, SessionLocal, init_db
from .security.validation import log_audit, validate_resolution
from .services import app_manager, file_manager
from .services.device_controller import device_controller
from .services.emulator_manager import emulator_manager
from .services.root_manager import root_manager
from .services.streaming_manager import streaming_manager
from .services.system_monitor import collect_metrics

app = FastAPI(title=settings.app_name, version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.allowed_origins,
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "DELETE"],
    allow_headers=["Authorization", "Content-Type"],
)

app.include_router(auth_router)


@app.on_event("startup")
def on_startup() -> None:
    init_db()


class DeviceSettingsPayload(BaseModel):
    device_name: str | None = None
    resolution: str | None = None
    density_dpi: int | None = None
    orientation: str | None = None
    ram_mb: int | None = None
    cpu_cores: int | None = None
    storage_gb: int | None = None


class InputPayload(BaseModel):
    action: str
    x: int | None = None
    y: int | None = None
    x2: int | None = None
    y2: int | None = None
    duration_ms: int | None = None
    text: str | None = None
    key_code: str | None = None


class RotatePayload(BaseModel):
    orientation: str


class PackagePayload(BaseModel):
    package_name: str


class ApkInstallPayload(BaseModel):
    apk_path: str


class MkdirPayload(BaseModel):
    path: str
    name: str


class RenamePayload(BaseModel):
    path: str
    new_name: str


@app.get("/api/health")
def health():
    return {"ok": True, "service": settings.app_name}


# ---- Device ----
@app.get("/api/device/status")
def device_status(_: dict = Depends(require_owner)):
    root_info = root_manager.get_status() if emulator_manager.adb_connected() else {
        "root_active": False,
        "magisk_installed": False,
        "su_available": False,
    }
    return emulator_manager.status_snapshot(root_info)


@app.get("/api/device/info")
def device_info(_: dict = Depends(require_owner)):
    cfg = emulator_manager.get_config()
    return {
        "device_name": cfg.device_name,
        "android_version": settings.android_version,
        "resolution": cfg.resolution,
        "density_dpi": cfg.density_dpi,
        "orientation": cfg.orientation,
        "ram_mb": cfg.ram_mb,
        "cpu_cores": cfg.cpu_cores,
        "storage_gb": cfg.storage_gb,
        "supported_resolutions": ["720x1600", "1080x2400", "1440x3120"],
        "supported_densities": [320, 420, 480],
        "avd_name": settings.avd_name,
    }


@app.post("/api/device/start")
def device_start(_: dict = Depends(require_owner)):
    ok, code, msg = emulator_manager.start()
    if not ok:
        raise HTTPException(status_code=503, detail=msg, headers={"X-SN-Error": code})
    return {"ok": True, "message": msg}


@app.post("/api/device/stop")
def device_stop(_: dict = Depends(require_owner)):
    ok, code, msg = emulator_manager.stop()
    if not ok:
        raise HTTPException(status_code=500, detail=msg, headers={"X-SN-Error": code})
    return {"ok": True, "message": msg}


@app.post("/api/device/restart")
def device_restart(_: dict = Depends(require_owner)):
    ok, code, msg = emulator_manager.restart()
    if not ok:
        raise HTTPException(status_code=503, detail=msg, headers={"X-SN-Error": code})
    return {"ok": True, "message": msg}


@app.post("/api/device/settings")
def device_settings(body: DeviceSettingsPayload, _: dict = Depends(require_owner)):
    with SessionLocal() as db:
        row = db.get(DeviceConfigRecord, 1)
        if row is None:
            raise HTTPException(status_code=500, detail="Device config not initialized.")
        if body.device_name:
            row.device_name = body.device_name.strip()[:80]
        if body.resolution:
            row.resolution = validate_resolution(body.resolution)
        if body.density_dpi:
            row.density_dpi = max(160, min(body.density_dpi, 640))
        if body.orientation in ("portrait", "landscape"):
            row.orientation = body.orientation
        if body.ram_mb:
            row.ram_mb = max(2048, min(body.ram_mb, 16384))
        if body.cpu_cores:
            row.cpu_cores = max(2, min(body.cpu_cores, 8))
        if body.storage_gb:
            row.storage_gb = max(16, min(body.storage_gb, 256))
        db.commit()
    log_audit("device", "SETTINGS", settings.avd_name, "OK", "Restart emulator to apply hardware allocation changes.")
    return {"ok": True, "message": "Settings saved. Restart the phone to apply hardware allocation changes."}


# ---- Monitoring ----
@app.get("/api/device/metrics")
def device_metrics(_: dict = Depends(require_owner)):
    root_active = False
    if emulator_manager.adb_connected():
        root_active = root_manager.get_status().get("root_active", False)
    return collect_metrics(root_active)


# ---- Root ----
@app.get("/api/root/status")
def root_status(_: dict = Depends(require_owner)):
    return root_manager.get_status()


@app.get("/api/root/verify")
def root_verify(_: dict = Depends(require_owner)):
    return root_manager.verify_root()


@app.get("/api/root/permissions")
def root_permissions(_: dict = Depends(require_owner)):
    return root_manager.list_permissions_and_logs()


@app.post("/api/root/permissions/grant")
def root_grant(body: PackagePayload, _: dict = Depends(require_owner)):
    ok, msg = root_manager.set_permission(body.package_name, True)
    return {"ok": ok, "message": msg}


@app.post("/api/root/permissions/revoke")
def root_revoke(body: PackagePayload, _: dict = Depends(require_owner)):
    ok, msg = root_manager.set_permission(body.package_name, False)
    return {"ok": ok, "message": msg}


# ---- Streaming & Remote Input ----
@app.post("/api/stream/session")
def stream_session(_: dict = Depends(require_owner)):
    return streaming_manager.create_session()


@app.get("/api/stream/status")
def stream_status(_: dict = Depends(require_owner)):
    return streaming_manager.status()


@app.post("/api/device/input")
def device_input(body: InputPayload, _: dict = Depends(require_owner)):
    ok, msg = device_controller.send_input(
        action=body.action,
        x=body.x,
        y=body.y,
        x2=body.x2,
        y2=body.y2,
        duration_ms=body.duration_ms,
        text=body.text,
        key_code=body.key_code,
    )
    return {"ok": ok, "message": msg}


@app.post("/api/device/rotate")
def device_rotate(body: RotatePayload, _: dict = Depends(require_owner)):
    ok, msg = device_controller.rotate(body.orientation)
    return {"ok": ok, "message": msg}


@app.post("/api/device/screenshot")
def device_screenshot(_: dict = Depends(require_owner)):
    ok, msg = device_controller.screenshot()
    return {"ok": ok, "message": msg}


# ---- Files ----
@app.get("/api/files")
def files_list(path: str = Query(default="/sdcard"), _: dict = Depends(require_owner)):
    return {"path": path, "files": file_manager.list_directory(path)}


@app.post("/api/files/upload")
async def files_upload(
    path: str = Query(default="/sdcard"),
    file: UploadFile = File(...),
    _: dict = Depends(require_owner),
):
    data = await file.read()
    ok, msg = file_manager.push_file(path, file.filename or "upload.bin", data)
    return {"ok": ok, "message": msg}


@app.get("/api/files/download")
def files_download(path: str = Query(...), _: dict = Depends(require_owner)):
    filename, data = file_manager.pull_file(path)
    return Response(
        content=data,
        media_type="application/octet-stream",
        headers={"Content-Disposition": f'attachment; filename="{filename}"'},
    )


@app.post("/api/files/mkdir")
def files_mkdir(body: MkdirPayload, _: dict = Depends(require_owner)):
    ok, msg = file_manager.make_folder(body.path, body.name)
    return {"ok": ok, "message": msg}


@app.post("/api/files/rename")
def files_rename(body: RenamePayload, _: dict = Depends(require_owner)):
    ok, msg = file_manager.rename_entry(body.path, body.new_name)
    return {"ok": ok, "message": msg}


@app.delete("/api/files")
def files_delete(path: str = Query(...), _: dict = Depends(require_owner)):
    ok, msg = file_manager.delete_entry(path)
    return {"ok": ok, "message": msg}


# ---- Applications ----
@app.get("/api/apps")
def apps_list(include_system: bool = Query(default=False), _: dict = Depends(require_owner)):
    return {"apps": app_manager.list_apps(include_system)}


@app.post("/api/apps/install")
def apps_install(body: ApkInstallPayload, _: dict = Depends(require_owner)):
    ok, msg = app_manager.install_apk_from_device(body.apk_path)
    return {"ok": ok, "message": msg}


@app.post("/api/apps/uninstall")
def apps_uninstall(body: PackagePayload, _: dict = Depends(require_owner)):
    ok, msg = app_manager.uninstall_app(body.package_name)
    return {"ok": ok, "message": msg}


@app.post("/api/apps/launch")
def apps_launch(body: PackagePayload, _: dict = Depends(require_owner)):
    ok, msg = app_manager.launch_app(body.package_name)
    return {"ok": ok, "message": msg}


@app.post("/api/apps/force-stop")
def apps_force_stop(body: PackagePayload, _: dict = Depends(require_owner)):
    ok, msg = app_manager.force_stop_app(body.package_name)
    return {"ok": ok, "message": msg}


@app.post("/api/apps/clear-data")
def apps_clear_data(body: PackagePayload, _: dict = Depends(require_owner)):
    ok, msg = app_manager.clear_app_data(body.package_name)
    return {"ok": ok, "message": msg}
