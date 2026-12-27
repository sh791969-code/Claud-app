# Production Deployment — SN CLOUD PHONE

- Run the FastAPI backend as a dedicated non-root systemd service bound to `127.0.0.1:8000`.
- Terminate TLS at Nginx with Let's Encrypt (`certbot --nginx -d cloud.yourdomain.com`).
- Set `SN_ALLOWED_ORIGINS` strictly to your trusted HTTPS client origin (never `*`).
- Persist `/var/lib/sn-cloud-phone/avds` and `sn_cloud_phone.db` on encrypted SSD storage with scheduled backups.
- In the Android app, enter `https://cloud.yourdomain.com` and your owner credentials inside the **Phones** tab.
