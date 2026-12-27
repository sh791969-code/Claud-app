from __future__ import annotations

import base64
import hashlib
import hmac
import json
import time
from collections import defaultdict, deque
from datetime import datetime, timezone
from fastapi import APIRouter, Depends, HTTPException, Request, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from pydantic import BaseModel

from ..config import settings
from ..security.validation import log_audit, verify_password

router = APIRouter(prefix="/api/auth", tags=["auth"])
bearer_scheme = HTTPBearer(auto_error=False)
_revoked_tokens: set[str] = set()
_login_attempts: dict[str, deque[float]] = defaultdict(deque)


class LoginRequest(BaseModel):
    username: str
    password: str


def _sign_token(username: str, role: str, exp: int) -> str:
    payload = json.dumps({"sub": username, "role": role, "exp": exp}, separators=(",", ":")).encode("utf-8")
    b64 = base64.urlsafe_b64encode(payload).rstrip(b"=").decode("ascii")
    sig = hmac.new(settings.session_secret.encode("utf-8"), b64.encode("ascii"), hashlib.sha256).hexdigest()
    return f"{b64}.{sig}"


def _verify_token(token: str) -> dict:
    if token in _revoked_tokens:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Session has been signed out.")
    parts = token.split(".")
    if len(parts) != 2:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid session token.")
    b64, sig = parts
    expected = hmac.new(settings.session_secret.encode("utf-8"), b64.encode("ascii"), hashlib.sha256).hexdigest()
    if not hmac.compare_digest(sig, expected):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid session signature.")
    padded = b64 + "=" * (-len(b64) % 4)
    try:
        payload = json.loads(base64.urlsafe_b64decode(padded.encode("ascii")))
    except Exception:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Malformed session payload.")
    if int(payload.get("exp", 0)) < int(time.time()):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Session expired. Sign in again.")
    return payload


def require_owner(creds: HTTPAuthorizationCredentials | None = Depends(bearer_scheme)) -> dict:
    if creds is None or creds.scheme.lower() != "bearer":
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Authentication required.")
    payload = _verify_token(creds.credentials)
    if payload.get("role") != "owner":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="Owner access required.")
    payload["_raw_token"] = creds.credentials
    return payload


def _check_rate_limit(client_ip: str) -> None:
    now = time.time()
    q = _login_attempts[client_ip]
    while q and now - q[0] > 60:
        q.popleft()
    if len(q) >= settings.rate_limit_login_per_min:
        raise HTTPException(status_code=429, detail="Too many login attempts. Wait one minute.")
    q.append(now)


@router.post("/login")
def login(body: LoginRequest, request: Request):
    client_ip = request.client.host if request.client else "unknown"
    _check_rate_limit(client_ip)

    if not settings.owner_password_hash:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="SN_OWNER_PASSWORD_HASH is not configured on the VPS. Generate a scrypt hash and set it in .env.",
        )

    username_ok = hmac.compare_digest(body.username.strip(), settings.owner_username)
    password_ok = verify_password(body.password, settings.owner_password_hash)
    if not (username_ok and password_ok):
        log_audit("auth", "LOGIN", body.username.strip(), "DENIED", f"ip={client_ip}")
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid owner credentials.")

    exp = int(time.time()) + settings.session_ttl_seconds
    token = _sign_token(settings.owner_username, "owner", exp)
    expires_at = datetime.fromtimestamp(exp, tz=timezone.utc).isoformat()
    log_audit("auth", "LOGIN", settings.owner_username, "OK", f"ip={client_ip}")
    return {
        "access_token": token,
        "token_type": "bearer",
        "username": settings.owner_username,
        "role": "owner",
        "expires_at": expires_at,
    }


@router.post("/logout")
def logout(owner: dict = Depends(require_owner)):
    _revoked_tokens.add(owner["_raw_token"])
    log_audit("auth", "LOGOUT", owner["sub"], "OK")
    return {"ok": True, "message": "Signed out."}


@router.get("/session")
def get_session(owner: dict = Depends(require_owner)):
    expires_at = datetime.fromtimestamp(int(owner["exp"]), tz=timezone.utc).isoformat()
    return {"username": owner["sub"], "role": owner["role"], "expires_at": expires_at}
