package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.InstalledVirtualAppEntity
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CoralRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary
import com.example.util.HostAppTransferHelper
import com.example.util.HostBatteryTelemetry
import com.example.util.HostMemoryTelemetry
import com.example.util.HostNetworkTelemetry
import com.example.util.InstalledHostApp
import java.util.Locale

@Composable
fun SettingsAppsPage(
    installedApps: List<InstalledVirtualAppEntity>,
    hostAppMap: Map<String, InstalledHostApp>,
    onOpenApp: (InstalledVirtualAppEntity) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    var cacheClearedMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (cacheClearedMsg != null) {
            item {
                Text(cacheClearedMsg!!, color = InfinixGreen, style = MaterialTheme.typography.labelSmall)
            }
        }
        items(installedApps, key = { "settings_app_${it.id}" }) { app ->
            val hostMatch = HostAppTransferHelper.extractPackageName(app.appKey)?.let { hostAppMap[it] }
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenApp(app) }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HostAppIcon(
                        hostApp = hostMatch,
                        fallbackLabel = app.name,
                        fallbackColor = Color(app.badgeColorHex),
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (hostMatch != null) "Transferred • Isolated" else app.category,
                            color = if (hostMatch != null) InfinixGreen else TextSecondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    IconButton(onClick = { cacheClearedMsg = "Cleared cache for ${app.name}" }) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = "Clear cache", tint = RealmeAmber, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onUninstallApp(app.appKey) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Uninstall ${app.name}", tint = CoralRose, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsBatteryPage(
    batteryTelemetry: HostBatteryTelemetry,
    batterySaver: Boolean,
    adaptiveBattery: Boolean,
    onToggleSaver: (Boolean) -> Unit,
    onToggleAdaptive: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (batteryTelemetry.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryFull,
                            contentDescription = null,
                            tint = InfinixGreen,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${batteryTelemetry.percent}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { batteryTelemetry.percent / 100f },
                        color = if (batteryTelemetry.percent > 20) InfinixGreen else CoralRose,
                        trackColor = ObsidianBg,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                    )
                    Text(
                        text = "${if (batteryTelemetry.isCharging) "Charging" else "On Battery"} • Temp: ${batteryTelemetry.temperatureC}°C (Live host reading)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
        item { SettingsToggleRow("Battery Saver", "Limit background animations inside Cloud", batterySaver, onToggleSaver) }
        item { SettingsToggleRow("Adaptive Battery", "Prioritize active Cloud apps", adaptiveBattery, onToggleAdaptive) }
    }
}

@Composable
fun SettingsStoragePage(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    installedAppsCount: Int,
    memoryTelemetry: HostMemoryTelemetry,
    onTurboBoost: () -> Unit
) {
    var cleanNotice by remember { mutableStateOf<String?>(null) }
    val usedGb = ((installedAppsCount * 0.14f) + 6.4f).coerceAtMost(phone.storageGb.toFloat())
    val usedRatio = (usedGb / phone.storageGb.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(color = ObsidianSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cloud Storage (${"%.1f".format(usedGb)} / ${phone.storageGb} GB)", color = Color.White, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { usedRatio },
                        color = brand.accentColor,
                        trackColor = ObsidianBg,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                    )
                    OutlinedButton(
                        onClick = { cleanNotice = "Cleaned temporary Cloud Phone cache" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Free Up Cache Space", color = RealmeAmber)
                    }
                    if (cleanNotice != null) {
                        Text(cleanNotice!!, color = InfinixGreen, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            Surface(color = ObsidianSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Memory, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Host RAM Engine", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                        Text("${memoryTelemetry.availableRamMb} MB free", color = CyberCyan, style = MaterialTheme.typography.labelSmall)
                    }
                    LinearProgressIndicator(
                        progress = { memoryTelemetry.usedPercent / 100f },
                        color = CyberCyan,
                        trackColor = ObsidianBg,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                    )
                    Button(
                        onClick = onTurboBoost,
                        colors = ButtonDefaults.buttonColors(containerColor = brand.accentColor),
                        modifier = Modifier.fillMaxWidth().testTag("turbo_boost_button")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = ObsidianBg)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("120Hz Turbo RAM Boost", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSecurityPage(
    appLockEnabled: Boolean,
    isolateContainer: Boolean,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleIsolate: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = AuroraPurple.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = AuroraPurple)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Cloud Phone redirects to host mobile apps are blocked inside the isolated container.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        item { SettingsToggleRow("Container Isolation", "Keep cookies, cache & sessions per Cloud Phone", isolateContainer, onToggleIsolate) }
        item { SettingsToggleRow("App Lock", "Require confirmation inside container", appLockEnabled, onToggleAppLock) }
    }
}

@Composable
fun SettingsAboutPage(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    templateChipset: String,
    networkTelemetry: HostNetworkTelemetry,
    developerOptions: Boolean,
    onToggleDevOptions: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = InfinixGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${brand.osSkin} • ${phone.androidVersion}", color = brand.accentColor, fontWeight = FontWeight.Bold)
                    }
                    InfoRow("Device Name", phone.name)
                    InfoRow("Model", phone.modelName)
                    InfoRow("Chipset", templateChipset)
                    InfoRow("RAM", "${phone.ramGb} GB + 8 GB Expansion")
                    InfoRow("Storage", "${phone.storageGb} GB")
                    InfoRow("Build Number", brand.buildId)
                    InfoRow("Internet Source", networkTelemetry.transportLabel)
                    InfoRow("Language", Locale.getDefault().displayName)
                }
            }
        }
        item {
            SettingsToggleRow("Developer Options", "Enable diagnostics inside Cloud Phone", developerOptions, onToggleDevOptions)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
        Text(value, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
