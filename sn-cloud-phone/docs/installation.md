# Installation Guide — SN CLOUD PHONE

## Prerequisites

- **Compute Server**: Ubuntu 22.04/24.04 VPS or bare-metal server with **nested virtualization / KVM (`/dev/kvm`)** enabled.
- **Minimum Specs (1 concurrent Android 14 phone)**: 4 vCPU, 8 GB RAM, 60 GB NVMe SSD.
- **Recommended (multiple phones)**: 8+ vCPU, 16–32 GB RAM, 120+ GB NVMe SSD.
- **Domain & TLS**: HTTPS domain pointing to the server IP.

## Steps

1. Run `sudo bash deployment/server-setup.sh`.
2. Run `sudo bash deployment/virtualization-setup.sh`.
3. Create a Python virtual environment inside `sn-cloud-phone/backend/` and install `fastapi`, `uvicorn`, `pydantic`.
4. Generate an owner scrypt password hash:
   ```bash
   python3 -c "import hashlib, os; s=os.urandom(16); h=hashlib.scrypt(b'YOUR_STRONG_PASSWORD', salt=s, n=2**14, r=8, p=1); print(f'{s.hex()}:{h.hex()}')"
   ```
5. Export required environment variables (`SN_OWNER_USERNAME`, `SN_OWNER_PASSWORD_HASH`, `SN_SESSION_SECRET`, `SN_ALLOWED_ORIGINS`, `SN_STREAM_BASE_URL`).
6. Launch FastAPI via `uvicorn main:app --host 127.0.0.1 --port 8000` behind Nginx TLS.
