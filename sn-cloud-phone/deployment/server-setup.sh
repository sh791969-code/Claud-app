#!/usr/bin/env bash
set -euo pipefail

# SN CLOUD PHONE — Ubuntu 22.04/24.04 Host Setup Script
# Installs baseline dependencies, Python venv, Nginx, Certbot, and KVM checks.

if [[ $EUID -ne 0 ]]; then
  echo "Run as root: sudo bash server-setup.sh"
  exit 1
fi

apt-get update
apt-get install -y python3 python3-venv python3-pip nginx certbot python3-certbot-nginx \
  qemu-kvm libvirt-daemon-system unzip curl openjdk-17-jdk cpu-checker ufw

echo "=== KVM Hardware Virtualization Check ==="
kvm-ok || echo "WARNING: /dev/kvm unavailable on this host. Real Android virtualization requires KVM."

mkdir -p /var/lib/sn-cloud-phone/avds /opt/sn-cloud-phone
chmod 750 /var/lib/sn-cloud-phone/avds

# Firewall: expose only SSH and HTTPS/HTTP (never expose ADB 5554-5682 publicly)
ufw allow OpenSSH
ufw allow 'Nginx Full'
ufw --force enable

echo "Host baseline setup complete. Next: run virtualization-setup.sh"
