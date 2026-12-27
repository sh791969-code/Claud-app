from __future__ import annotations

from datetime import datetime, timezone
from sqlalchemy import Boolean, Column, DateTime, Integer, String, create_engine
from sqlalchemy.orm import declarative_base, sessionmaker

from .config import settings

connect_args = {"check_same_thread": False} if settings.database_url.startswith("sqlite") else {}
engine = create_engine(settings.database_url, connect_args=connect_args, future=True)
SessionLocal = sessionmaker(bind=engine, autocommit=False, autoflush=False, future=True)
Base = declarative_base()


def utc_now() -> datetime:
    return datetime.now(timezone.utc)


class RootPermissionRecord(Base):
    __tablename__ = "root_permissions"

    package_name = Column(String(255), primary_key=True)
    app_name = Column(String(255), nullable=False)
    granted = Column(Boolean, nullable=False, default=False)
    updated_at = Column(DateTime, nullable=False, default=utc_now)


class AuditLogRecord(Base):
    __tablename__ = "audit_logs"

    id = Column(Integer, primary_key=True, autoincrement=True)
    timestamp = Column(DateTime, nullable=False, default=utc_now)
    category = Column(String(64), nullable=False)
    action = Column(String(128), nullable=False)
    target = Column(String(255), nullable=False, default="")
    status = Column(String(32), nullable=False)
    detail = Column(String(1024), nullable=False, default="")


class DeviceConfigRecord(Base):
    __tablename__ = "device_config"

    id = Column(Integer, primary_key=True)
    device_name = Column(String(128), nullable=False)
    resolution = Column(String(32), nullable=False)
    density_dpi = Column(Integer, nullable=False)
    orientation = Column(String(16), nullable=False)
    ram_mb = Column(Integer, nullable=False)
    cpu_cores = Column(Integer, nullable=False)
    storage_gb = Column(Integer, nullable=False)
    last_boot_time = Column(String(64), nullable=True)


def init_db() -> None:
    Base.metadata.create_all(bind=engine)
    with SessionLocal() as db:
        existing = db.get(DeviceConfigRecord, 1)
        if existing is None:
            db.add(
                DeviceConfigRecord(
                    id=1,
                    device_name=settings.device_name,
                    resolution=settings.default_resolution,
                    density_dpi=settings.default_density_dpi,
                    orientation="portrait",
                    ram_mb=settings.default_ram_mb,
                    cpu_cores=settings.default_cpu_cores,
                    storage_gb=settings.default_storage_gb,
                    last_boot_time=None,
                )
            )
            db.commit()


def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
