package com.example.local.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.local.SnLocalUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

@Composable
fun SnLocalDeviceInfoScreen(
    state: SnLocalUiState,
    glowEnabled: Boolean,
    onRefresh: () -> Unit
) {
    val snap = state.telemetry
    val specs = snap?.specs
    val cpu = snap?.cpu
    val ram = snap?.ram
    val storage = snap?.storage
    val battery = snap?.battery
    val network = snap?.network
    val virt = state.virtualizationReport

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hardware Monitor",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "100% live readings from host Android APIs",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("monitor_refresh_button")) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh hardware metrics", tint = ElectricBlueBright)
                }
            }
        }

        if (ram != null && storage != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalMetricBox(
                        title = "RAM Used",
                        value = "${ram.usedPercent}%",
                        subtitle = "${ram.availableMb} MB free",
                        icon = Icons.Filled.Memory,
                        accent = CyberCyan,
                        progress = ram.usedPercent / 100f,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    LocalMetricBox(
                        title = "Storage Used",
                        value = "${storage.usedPercent}%",
                        subtitle = "${formatLocalBytes(storage.availableBytes)} free",
                        icon = Icons.Filled.Storage,
                        accent = EmeraldMint,
                        progress = storage.usedPercent / 100f,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (cpu != null && battery != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalMetricBox(
                        title = "CPU Cores",
                        value = "${cpu.coreCount}",
                        subtitle = cpu.currentFreqMhz,
                        icon = Icons.Filled.DeveloperBoard,
                        accent = ElectricBlueBright,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    LocalMetricBox(
                        title = "Battery",
                        value = "${battery.percent}%",
                        subtitle = "${"%.1f".format(battery.temperatureC)} °C • ${battery.statusLabel}",
                        icon = Icons.Filled.BatteryFull,
                        accent = RealmeAmber,
                        progress = battery.percent / 100f,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SpecSection("CPU & Architecture", Icons.Filled.DeveloperBoard, ElectricBlueBright, glowEnabled) {
                SpecRow("Processor Cores", cpu?.coreCount?.toString() ?: "—")
                SpecRow("Primary ABI", specs?.primaryAbi ?: "—")
                SpecRow("Supported ABIs", specs?.supportedAbis ?: "—")
                SpecRow("Current Clock", cpu?.currentFreqMhz ?: "—")
                SpecRow("Max Clock", cpu?.maxFreqMhz ?: "—")
                SpecRow("Thermal Sensor", cpu?.cpuTempC ?: "—")
            }
        }

        item {
            SpecSection("Host Device & Android OS", Icons.Filled.PhoneAndroid, CyberCyan, glowEnabled) {
                SpecRow("Manufacturer / Brand", specs?.let { "${it.manufacturer} / ${it.brand}" } ?: "—")
                SpecRow("Model", specs?.model ?: "—")
                SpecRow("Device Codename", specs?.device ?: "—")
                SpecRow("Hardware / Board", specs?.let { "${it.hardware} / ${it.board}" } ?: "—")
                SpecRow("Android Version", specs?.let { "Android ${it.androidVersion} (API ${it.sdkInt})" } ?: "—")
                SpecRow("Security Patch", specs?.securityPatch ?: "—")
                SpecRow("Build ID", specs?.buildId ?: "—")
                SpecRow("Kernel", specs?.kernelVersion ?: "—")
                SpecRow("Display", specs?.let { "${it.displayResolution} • ${it.densityDpi} DPI • ${it.refreshRateHz}Hz" } ?: "—")
            }
        }

        if (virt != null) {
            item {
                SpecSection(
                    title = "Android 14 Virtualization Check",
                    icon = Icons.Filled.ViewInAr,
                    accent = if (virt.localEngineReady) EmeraldMint else RealmeAmber,
                    glowEnabled = glowEnabled
                ) {
                    LocalPillBadge(
                        text = virt.statusHeadline,
                        color = if (virt.localEngineReady) EmeraldMint else RealmeAmber
                    )
                    SpecRow("ARM64 Compatible", if (virt.isArm64) "Yes (${virt.primaryAbi})" else "No")
                    SpecRow("/dev/kvm Node", if (virt.kvmDeviceExists) (if (virt.kvmAccessible) "Accessible" else "OS Restricted") else "Not Found")
                    SpecRow("AVF System Feature", if (virt.avfFeatureDeclared) "Declared" else "Not Declared")
                    SpecRow("VM Privilege", if (virt.managesVmPermissionGranted) "Granted" else "Restricted")
                    SpecRow("Local Android 14 Image", if (virt.android14ImageFound) "Detected" else "Not Installed")
                    Text(
                        text = virt.honestExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            SpecSection("Memory (RAM)", Icons.Filled.Memory, CyberCyan, glowEnabled) {
                SpecRow("Total RAM", ram?.let { "${it.totalMb} MB (${"%.1f".format(it.totalMb / 1024f)} GB)" } ?: "—")
                SpecRow("Used RAM", ram?.let { "${it.usedMb} MB (${it.usedPercent}%)" } ?: "—")
                SpecRow("Available RAM", ram?.let { "${it.availableMb} MB" } ?: "—")
                SpecRow("Low Memory State", if (ram?.lowMemory == true) "Yes" else "No")
            }
        }

        item {
            SpecSection("Internal Storage", Icons.Filled.Storage, EmeraldMint, glowEnabled) {
                SpecRow("Total", storage?.let { formatLocalBytes(it.totalBytes) } ?: "—")
                SpecRow("Used", storage?.let { "${formatLocalBytes(it.usedBytes)} (${it.usedPercent}%)" } ?: "—")
                SpecRow("Available", storage?.let { formatLocalBytes(it.availableBytes) } ?: "—")
            }
        }

        item {
            SpecSection("Battery & Power", Icons.Filled.BatteryFull, RealmeAmber, glowEnabled) {
                SpecRow("Level", battery?.let { "${it.percent}%" } ?: "—")
                SpecRow("Status", battery?.statusLabel ?: "—")
                SpecRow("Power Source", battery?.pluggedLabel ?: "—")
                SpecRow("Health", battery?.healthLabel ?: "—")
                SpecRow("Technology", battery?.technology ?: "—")
                SpecRow("Temperature", battery?.let { "${"%.1f".format(it.temperatureC)} °C" } ?: "—")
                SpecRow("Voltage", battery?.let { "${it.voltageMv} mV" } ?: "—")
            }
        }

        item {
            SpecSection("Network", Icons.Filled.NetworkCheck, CyberCyan, glowEnabled) {
                SpecRow("Status", if (network?.isConnected == true) "Connected" else "Offline")
                SpecRow("Transport", network?.transportLabel ?: "—")
                SpecRow("Metered", if (network?.isMetered == true) "Yes" else "No")
                SpecRow("Link Speed", network?.let { if (it.downstreamMbps > 0) "~${it.downstreamMbps} Mbps" else "—" } ?: "—")
            }
        }
    }
}

@Composable
private fun SpecSection(
    title: String,
    icon: ImageVector,
    accent: Color,
    glowEnabled: Boolean,
    content: @Composable () -> Unit
) {
    GlowCard(glowEnabled = glowEnabled, accent = accent) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            content()
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
    }
}
