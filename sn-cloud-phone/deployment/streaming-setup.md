# WebRTC Streaming Setup (SN CLOUD PHONE)

Each `ONLINE` virtual phone exposes its display via a real WebRTC streaming gateway (such as `ws-scrcpy`, `scrcpy` + Janus/MediaMTX, or Google Cuttlefish WebRTC).

## Architecture

1. Virtual Android emulator runs locally on the KVM host bound to loopback ADB (`emulator-5554`, `5556`, ...).
2. A per-device streaming worker captures the Android framebuffer via `scrcpy`/WebRTC and publishes it to `https://stream.yourdomain.com/<device_id>`.
3. Nginx terminates TLS and requires session authentication before forwarding WebRTC signaling or WebSocket traffic.
4. Set `SN_STREAM_BASE_URL=https://stream.yourdomain.com` in the FastAPI backend environment so `/api/devices` returns `stream_url` only when a device is genuinely `ONLINE`.

## Security Checklist

- Never expose ADB console ports (`5554-5682`) or VNC ports directly to the public internet.
- Always enforce HTTPS/WSS (`wss://`) in production.
- Bind backend streaming workers to `127.0.0.1` behind Nginx reverse proxy.
