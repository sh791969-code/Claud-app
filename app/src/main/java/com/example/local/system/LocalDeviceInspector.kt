package com.example.local.system

import android.app.ActivityManager
import android.content.Context
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.Display
import java.io.File

data class DeviceSpecSnapshot(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val hardware: String,
    val board: String,
    val androidVersion: String,
    val sdkInt: Int,
    val securityPatch: String,
    val buildId: String,
    val supportedAbis: String,
    val primaryAbi: String,
    val kernelVersion: String,
    val displayResolution: String,
    val densityDpi: Int,
    val refreshRateHz: Int
)

data class CpuSnapshot(
    val coreCount: Int,
    val currentFreqMhz: String,
    val maxFreqMhz: String,
    val cpuTempC: String
)

data class RamSnapshot(
    val totalMb: Long,
    val availableMb: Long,
    val usedMb: Long,
    val usedPercent: Int,
    val lowMemory: Boolean
)

data class StorageSnapshot(
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val usedPercent: Int
)

data class BatterySnapshot(
    val percent: Int,
    val isCharging: Boolean,
    val statusLabel: String,
    val pluggedLabel: String,
    val healthLabel: String,
    val technology: String,
    val temperatureC: Float,
    val voltageMv: Int
)

data class NetworkSnapshot(
    val isConnected: Boolean,
    val transportLabel: String,
    val isMetered: Boolean,
    val downstreamMbps: Int
)

data class LocalTelemetrySnapshot(
    val specs: DeviceSpecSnapshot,
    val cpu: CpuSnapshot,
    val ram: RamSnapshot,
    val storage: StorageSnapshot,
    val battery: BatterySnapshot,
    val network: NetworkSnapshot,
    val capturedAtMs: Long
)

object LocalDeviceInspector {
    fun readSnapshot(context: Context): LocalTelemetrySnapshot {
        return LocalTelemetrySnapshot(
            specs = readDeviceSpecs(context),
            cpu = readCpu(),
            ram = readRam(context),
            storage = readStorage(),
            battery = readBattery(context),
            network = readNetwork(context),
            capturedAtMs = System.currentTimeMillis()
        )
    }

    private fun readDeviceSpecs(context: Context): DeviceSpecSnapshot {
        val dm = context.resources.displayMetrics
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshRate = display?.refreshRate?.toInt() ?: 60

        val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH
        } else {
            "N/A"
        }

        return DeviceSpecSnapshot(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            brand = Build.BRAND.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            device = Build.DEVICE,
            hardware = Build.HARDWARE,
            board = Build.BOARD,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            securityPatch = securityPatch,
            buildId = Build.DISPLAY,
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(", "),
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown",
            kernelVersion = System.getProperty("os.version") ?: "Unavailable",
            displayResolution = "${dm.widthPixels} × ${dm.heightPixels}",
            densityDpi = dm.densityDpi,
            refreshRateHz = refreshRate
        )
    }

    private fun readCpu(): CpuSnapshot {
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val curKhz = readSysfsLong("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
        val maxKhz = readSysfsLong("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
        val rawTemp = readSysfsLong("/sys/class/thermal/thermal_zone0/temp")
        val tempLabel = if (rawTemp != null && rawTemp > 0L) {
            val c = if (rawTemp > 1000L) rawTemp / 1000f else rawTemp.toFloat()
            if (c in 10f..110f) "${"%.1f".format(c)} °C" else "Unavailable"
        } else {
            "Restricted by OS"
        }
        return CpuSnapshot(
            coreCount = cores,
            currentFreqMhz = if (curKhz != null && curKhz > 0L) "${curKhz / 1000L} MHz" else "Restricted",
            maxFreqMhz = if (maxKhz != null && maxKhz > 0L) "${maxKhz / 1000L} MHz" else "Restricted",
            cpuTempC = tempLabel
        )
    }

    private fun readSysfsLong(path: String): Long? = runCatching {
        val f = File(path)
        if (!f.exists() || !f.canRead()) return@runCatching null
        f.readText().trim().toLongOrNull()
    }.getOrNull()

    private fun readRam(context: Context): RamSnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val totalMb = (info.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (info.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val usedPct = ((usedMb.toFloat() / totalMb.toFloat()) * 100f).toInt().coerceIn(0, 100)
        return RamSnapshot(totalMb, availMb, usedMb, usedPct, info.lowMemory)
    }

    private fun readStorage(): StorageSnapshot {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes.coerceAtLeast(1L)
        val available = stat.availableBytes.coerceAtLeast(0L)
        val used = (total - available).coerceAtLeast(0L)
        val pct = ((used.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        return StorageSnapshot(total, available, used, pct)
    }

    private fun readBattery(context: Context): BatterySnapshot {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100) / scale).coerceIn(0, 100) else 0

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val statusLabel = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val pluggedLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Battery"
        }

        val health = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val healthLabel = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Unknown"
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0

        return BatterySnapshot(
            percent = pct,
            isCharging = isCharging,
            statusLabel = statusLabel,
            pluggedLabel = pluggedLabel,
            healthLabel = healthLabel,
            technology = tech,
            temperatureC = tempTenths / 10f,
            voltageMv = voltage
        )
    }

    private fun readNetwork(context: Context): NetworkSnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return NetworkSnapshot(false, "Offline", false, 0)
        val active = cm.activeNetwork ?: return NetworkSnapshot(false, "Offline", false, 0)
        val caps = cm.getNetworkCapabilities(active) ?: return NetworkSnapshot(false, "Offline", false, 0)
        val connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val transport = when {
            !connected -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Connected"
        }
        val metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        val downstreamMbps = (caps.linkDownstreamBandwidthKbps / 1000).coerceAtLeast(0)
        return NetworkSnapshot(connected, transport, metered, downstreamMbps)
    }
}
