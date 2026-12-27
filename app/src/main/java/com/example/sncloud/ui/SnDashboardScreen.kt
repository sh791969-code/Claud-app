package com.example.sncloud.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sncloud.SnUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

@Composable
fun SnDashboardScreen(
    state: SnUiState,
    onRefresh: () -> Unit,
    onStartPhone: () -> Unit,
    onStopPhone: () -> Unit,
    onRestartPhone: () -> Unit,
    onOpenPhone: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRoot: () -> Unit,
    onOpenMonitor: () -> Unit
) {
    val status = state.deviceStatus
    val metrics = state.metrics
    val busy = state.actionInProgress != null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SN CLOUD PHONE",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${status?.deviceName ?: "SN Pixel Cloud"} • ${status?.androidVersion ?: "Android 14"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Row {
                    IconButton(
                        onClick = onOpenMonitor,
                        modifier = Modifier.testTag("sn_open_monitor_button")
                    ) {
                        Icon(Icons.Filled.MonitorHeart, contentDescription = "System monitoring", tint = CyberCyan)
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("sn_dashboard_refresh")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh status", tint = ElectricBlueBright)
                    }
                }
            }
        }

        // Primary Device Status Hero Card
        item {
            SnCard(
                borderColor = if (status?.online == true) ElectricBlueBright.copy(alpha = 0.6f) else ObsidianCardBorder
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status?.deviceName ?: "SN Pixel Cloud",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Emulator: ${status?.emulatorStatus ?: "UNKNOWN"} • KVM: ${if (status?.kvmAvailable == true) "READY" else "CHECK"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        SnStatusBadge(
                            label = if (status?.online == true) "ONLINE" else "OFFLINE",
                            active = status?.online == true
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SnStatusBadge(
                            label = if (status?.rootActive == true) "ROOT ACTIVE" else "ROOT INACTIVE",
                            active = status?.rootActive == true,
                            activeColor = CyberCyan,
                            inactiveColor = RealmeAmber
                        )
                        SnStatusBadge(
                            label = status?.networkStatus ?: "DISCONNECTED",
                            active = status?.networkStatus.equals("CONNECTED", ignoreCase = true) ||
                                status?.networkStatus.equals("ONLINE", ignoreCase = true),
                            activeColor = EmeraldMint,
                            inactiveColor = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Uptime", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = formatUptime(metrics?.uptimeSeconds ?: status?.uptimeSeconds ?: 0L),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Last Boot", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = status?.lastBootTime ?: "—",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }

                    if (!status?.errorDetail.isNullOrBlank()) {
                        Surface(
                            color = ErrorRed.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = status?.errorDetail.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Main Action Buttons (Real Backend Operations)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Device Controls",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartPhone,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sn_start_phone_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("START PHONE", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onStopPhone,
                        enabled = !busy,
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sn_stop_phone_button")
                    ) {
                        Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("STOP PHONE", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRestartPhone,
                        enabled = !busy,
                        border = BorderStroke(1.dp, RealmeAmber.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RealmeAmber),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sn_restart_phone_button")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RESTART PHONE", maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onOpenPhone,
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurfaceVariant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sn_open_phone_button")
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("OPEN PHONE", color = CyberCyan, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sn_device_settings_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("DEVICE SETTINGS", color = Color.White, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onOpenRoot,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sn_open_root_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ROOT MANAGER", color = CyberCyan, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Live Telemetry Grid (strictly real backend metrics — shows "—" when offline)
        item {
            Text(
                text = "Live System Telemetry",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SnMetricTile(
                        title = "CPU Usage",
                        value = metrics?.let { "${"%.1f".format(it.cpuPercent)}%" } ?: "—",
                        icon = Icons.Filled.Speed,
                        accent = ElectricBlueBright,
                        progress = metrics?.let { (it.cpuPercent / 100.0).toFloat() },
                        modifier = Modifier.weight(1f)
                    )
                    SnMetricTile(
                        title = "RAM Usage",
                        value = metrics?.let { "${it.ramUsedMb} MB" } ?: "—",
                        subtitle = metrics?.let { "of ${it.ramTotalMb} MB" } ?: "No live data",
                        icon = Icons.Filled.Memory,
                        accent = CyberCyan,
                        progress = metrics?.takeIf { it.ramTotalMb > 0 }?.let { it.ramUsedMb.toFloat() / it.ramTotalMb.toFloat() },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SnMetricTile(
                        title = "Storage Usage",
                        value = metrics?.let { "${"%.1f".format(it.diskUsedGb)} GB" } ?: "—",
                        subtitle = metrics?.let { "${"%.1f".format(it.diskAvailableGb)} GB free" } ?: "No live data",
                        icon = Icons.Filled.Storage,
                        accent = EmeraldMint,
                        progress = metrics?.takeIf { it.diskTotalGb > 0 }?.let { (it.diskUsedGb / it.diskTotalGb).toFloat() },
                        modifier = Modifier.weight(1f)
                    )
                    SnMetricTile(
                        title = "Network",
                        value = status?.networkStatus ?: "—",
                        subtitle = metrics?.let { "↓${it.networkRxKb}KB ↑${it.networkTxKb}KB" } ?: "No live data",
                        icon = Icons.Filled.NetworkCheck,
                        accent = RealmeAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SnCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Text(
                        text = metrics?.timestamp?.let { "Last backend update: $it" }
                            ?: "Waiting for backend metrics response.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
