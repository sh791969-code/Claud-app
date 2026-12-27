FROM python:3.12-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY app ./app

# Note: Android Emulator requires KVM (/dev/kvm) and runs best directly on the Ubuntu host
# (or with explicit device passthrough). This container runs the FastAPI control plane.
EXPOSE 8000
CMD ["uvicorn", "app.main:app", "--host", "127.0.0.1", "--port", "8000"]
