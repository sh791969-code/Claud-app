package com.example.local.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.local.LocalNavDestination
import com.example.local.SnLocalUiState
import com.example.local.data.SnLocalPreferences
import com.example.local.system.LocalRootState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

@Composable
fun SnLocalDashboardScreen(
    state: SnLocalUiState,
    prefs: SnLocalPreferences,
    onRefresh: () -> Unit,
    onNavigate: (LocalNavDestination) -> Unit
) {
    val snap = state.telemetry
    val specs = snap?.specs
    val ram = snap?.ram
    val storage = snap?.storage
    val battery = snap?.battery
    val network = snap?.network
    val root = state.rootReport
    val glow = prefs.blueGlowEnabled
    val compact = prefs.compactDashboard

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElectricBlue.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = "SN Cloud Phone",
                            tint = ElectricBlueBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "SN CLOUD PHONE",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "VPS-Free Local Android Edition",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("local_dashboard_refresh")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh telemetry", tint = ElectricBlueBright)
                }
            }
        }

        // Device Hero Status Card
        item {
            GlowCard(glowEnabled = glow) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.customDeviceLabel.ifBlank {
                                    specs?.let { "${it.manufacturer} ${it.model}" } ?: "Reading device..."
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = specs?.let { "Android ${it.androidVersion} (API ${it.sdkInt}) • ${it.buildId}" }
                                    ?: "Loading Android specs",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        LocalPillBadge(text = "LOCAL READY", color = EmeraldMint)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LocalPillBadge(
                            text = "OFFLINE OK",
                            color = CyberCyan
                        )
                        val rootColor = when (root?.rootState) {
                            LocalRootState.ROOT_ACTIVE -> EmeraldMint
                            LocalRootState.SU_FOUND_UNVERIFIED -> RealmeAmber
                            LocalRootState.ROOT_DENIED -> ErrorRed
                            else -> TextSecondary
                        }
                        LocalPillBadge(
                            text = if (root?.rootState == LocalRootState.ROOT_ACTIVE) "ROOTED" else "NO ROOT",
                            color = rootColor
                        )
                    }

                    Surface(
                        color = Color(0xFF070E1C),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Text(
                                text = "100% on-device management — no VPS, server, or paid API used.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Real Hardware Telemetry Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalMetricBox(
                        title = "RAM Usage",
                        value = ram?.let { "${it.usedPercent}%" } ?: "—",
                        subtitle = ram?.let { "${it.availableMb} MB free / ${it.totalMb} MB" } ?: "Reading",
                        icon = Icons.Filled.Memory,
                        accent = ElectricBlueBright,
                        progress = ram?.let { it.usedPercent / 100f },
                        compact = compact,
                        modifier = Modifier.weight(1f)
                    )
                    LocalMetricBox(
                        title = "Storage",
                        value = storage?.let { "${it.usedPercent}%" } ?: "—",
                        subtitle = storage?.let { "${formatLocalBytes(it.availableBytes)} free" } ?: "Reading",
                        icon = Icons.Filled.Storage,
                        accent = CyberCyan,
                        progress = storage?.let { it.usedPercent / 100f },
                        compact = compact,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalMetricBox(
                        title = "Battery",
                        value = battery?.let { "${it.percent}%" } ?: "—",
                        subtitle = battery?.let { "${it.statusLabel} • ${"%.1f".format(it.temperatureC)}°C" } ?: "Reading",
                        icon = if (battery?.isCharging == true) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryFull,
                        accent = if (battery?.isCharging == true) EmeraldMint else RealmeAmber,
                        progress = battery?.let { it.percent / 100f },
                        compact = compact,
                        modifier = Modifier.weight(1f)
                    )
                    LocalMetricBox(
                        title = "Network",
                        value = network?.transportLabel ?: "Offline",
                        subtitle = network?.let {
                            if (it.isConnected) "${if (it.isMetered) "Metered" else "Unmetered"} • ${it.downstreamMbps} Mbps"
                            else "Local mode active"
                        } ?: "Offline",
                        icon = Icons.Filled.NetworkCheck,
                        accent = if (network?.isConnected == true) EmeraldMint else TextSecondary,
                        compact = compact,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6 Requested Premium Action Buttons
        item {
            Text(
                text = "Quick Controls",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalActionTile(
                        label = "OPEN PHONE",
                        subtitle = "Local interface",
                        icon = Icons.Filled.PhoneAndroid,
                        accent = ElectricBlueBright,
                        glowEnabled = glow,
                        modifier = Modifier.weight(1f).testTag("btn_open_phone"),
                        onClick = { onNavigate(LocalNavDestination.PHONE) }
                    )
                    LocalActionTile(
                        label = "DEVICE INFO",
                        subtitle = "Specs & sensors",
                        icon = Icons.Filled.Info,
                        accent = CyberCyan,
                        glowEnabled = glow,
                        modifier = Modifier.weight(1f).testTag("btn_device_info"),
                        onClick = { onNavigate(LocalNavDestination.DEVICE_INFO) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalActionTile(
                        label = "APP MANAGER",
                        subtitle = "Open & manage",
                        icon = Icons.Filled.Apps,
                        accent = EmeraldMint,
                        glowEnabled = glow,
                        modifier = Modifier.weight(1f).testTag("btn_app_manager"),
                        onClick = { onNavigate(LocalNavDestination.APPS) }
                    )
                    LocalActionTile(
                        label = "FILE MANAGER",
                        subtitle = "SAF & APK",
                        icon = Icons.Filled.Folder,
                        accent = RealmeAmber,
                        glowEnabled = glow,
                        modifier = Modifier.weight(1f).testTag("btn_file_manager"),
                        onClick = { onNavigate(LocalNavDestination.FILES) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocalActionTile(
                        label = "ROOT MANAGER",
                        subtitle = "SU & Magisk check",
                        icon = Icons.Filled.AdminPanelSettings,
                        accent = Color(0xFF8B5CF6),
                        glowEnabled = glow,
                        modifier = Modifier.weight(1f).testTag("btn_root_manager"),
                        onClick = { onNavigate(LocalNavDestination.ROOT) }
                    )
                    LocalActionTile(
                        label = "SETTINGS",
                        subtitle = "Offline prefs & logs",
                        icon = Icons.Filled.Settings,
                        accent = ElectricBlueBright,
                        glowEnabled = glow,
                        modifier = Modifier.weight(1f).testTag("btn_settings"),
                        onClick = { onNavigate(LocalNavDestination.SETTINGS) }
                    )
                }
            }
        }
    }
}
