package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager

data class HostMemoryTelemetry(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val usedPercent: Int
)

data class HostNetworkTelemetry(
    val isConnected: Boolean,
    val transportLabel: String,
    val isWifi: Boolean,
    val isCellular: Boolean,
    val isMetered: Boolean,
    val downstreamMbps: Int
)

data class HostBatteryTelemetry(
    val percent: Int,
    val isCharging: Boolean,
    val temperatureC: Float
)

data class InstalledHostApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

object HostTelemetryHelper {
    fun readMemoryTelemetry(context: Context): HostMemoryTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedPct = (((totalMb - availMb).toFloat() / totalMb.toFloat()) * 100f)
            .toInt()
            .coerceIn(0, 100)
        return HostMemoryTelemetry(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            usedPercent = usedPct
        )
    }

    fun readNetworkTelemetry(context: Context): HostNetworkTelemetry {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return HostNetworkTelemetry(false, "Offline", false, false, false, 0)
        val activeNetwork = cm.activeNetwork
            ?: return HostNetworkTelemetry(false, "Offline", false, false, false, 0)
        val caps = cm.getNetworkCapabilities(activeNetwork)
            ?: return HostNetworkTelemetry(false, "Offline", false, false, false, 0)

        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val isCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        val isEthernet = caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        val isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        val downstreamMbps = (caps.linkDownstreamBandwidthKbps / 1000).coerceAtLeast(0)

        val label = when {
            !hasInternet -> "No Internet"
            isWifi -> "Wi-Fi Connected"
            isCellular -> "Mobile Data"
            isEthernet -> "Ethernet"
            else -> "Connected"
        }

        return HostNetworkTelemetry(
            isConnected = hasInternet,
            transportLabel = label,
            isWifi = isWifi,
            isCellular = isCellular,
            isMetered = isMetered,
            downstreamMbps = downstreamMbps
        )
    }

    fun readBatteryTelemetry(context: Context): HostBatteryTelemetry {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100) / scale).coerceIn(0, 100) else 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300
        return HostBatteryTelemetry(
            percent = pct,
            isCharging = isCharging,
            temperatureC = tempTenths / 10f
        )
    }

    fun loadLaunchableHostApps(context: Context): List<InstalledHostApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val ownPkg = context.packageName
        return resolved
            .asSequence()
            .filter { it.activityInfo.packageName != ownPkg }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                InstalledHostApp(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                    icon = runCatching { info.loadIcon(pm) }.getOrNull()
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }
}
