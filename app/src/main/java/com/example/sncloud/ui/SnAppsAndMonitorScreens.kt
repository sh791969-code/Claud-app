package com.example.sncloud.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sncloud.DeviceSettingsUpdate
import com.example.sncloud.InstalledAppEntry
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
fun SnAppsScreen(
    state: SnUiState,
    onRefresh: (Boolean) -> Unit,
    onUploadAndInstallApk: (Uri) -> Unit,
    onLaunch: (String) -> Unit,
    onForceStop: (String) -> Unit,
    onClearData: (String) -> Unit,
    onUninstall: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var confirmUninstall by remember { mutableStateOf<InstalledAppEntry?>(null) }
    var confirmClear by remember { mutableStateOf<InstalledAppEntry?>(null) }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onUploadAndInstallApk(uri)
    }

    val filtered = remember(state.installedApps, search) {
        state.installedApps.filter {
            search.isBlank() ||
                it.appName.contains(search, ignoreCase = true) ||
                it.packageName.contains(search, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Installed Apps (${filtered.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                IconButton(onClick = { onRefresh(state.includeSystemApps) }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh apps", tint = ElectricBlueBright)
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search name or package") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.includeSystemApps,
                        onCheckedChange = { onRefresh(it) }
                    )
                    Text("Include system apps", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Button(
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Install APK")
                }
            }
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                SnCard {
                    Text(
                        text = "No apps loaded from the Android 14 package manager. Ensure the emulator is running.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Android, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${app.packageName}${if (app.versionName.isNotBlank()) " • v${app.versionName}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onLaunch(app.packageName) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = CyberCyan)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Launch", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                }
                                OutlinedButton(
                                    onClick = { onForceStop(app.packageName) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.StopCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = RealmeAmber)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stop", style = MaterialTheme.typography.labelSmall, color = RealmeAmber)
                                }
                                IconButton(onClick = { confirmClear = app }) {
                                    Icon(Icons.Filled.CleaningServices, contentDescription = "Clear app data", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                                if (!app.isSystem) {
                                    IconButton(onClick = { confirmUninstall = app }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Uninstall", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    confirmClear?.let { app ->
        AlertDialog(
            onDismissRequest = { confirmClear = null },
            title = { Text("Clear App Data?") },
            text = { Text("Clear all saved data for ${app.appName} (${app.packageName})?") },
            confirmButton = {
                Button(onClick = {
                    onClearData(app.packageName)
                    confirmClear = null
                }) { Text("Clear Data") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = null }) { Text("Cancel") } }
        )
    }

    confirmUninstall?.let { app ->
        AlertDialog(
            onDismissRequest = { confirmUninstall = null },
            title = { Text("Uninstall ${app.appName}?") },
            text = { Text("Remove ${app.packageName} from the cloud phone?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        onUninstall(app.packageName)
                        confirmUninstall = null
                    }
                ) { Text("Uninstall", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { confirmUninstall = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SnMonitoringScreen(
    state: SnUiState,
    onRefresh: () -> Unit,
    onToggleAutoRefresh: (Boolean) -> Unit
) {
    val m = state.metrics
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
                Text(
                    text = "System Monitoring",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh metrics", tint = ElectricBlueBright)
                }
            }
        }

        item {
            SnCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Auto-refresh every 5s", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("Real VPS & Android telemetry only", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Switch(checked = state.autoRefreshMetrics, onCheckedChange = onToggleAutoRefresh)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SnMetricTile(
                    title = "CPU Usage",
                    value = m?.let { "${"%.1f".format(it.cpuPercent)}%" } ?: "—",
                    icon = Icons.Filled.Speed,
                    accent = ElectricBlueBright,
                    progress = m?.let { (it.cpuPercent / 100.0).toFloat() },
                    modifier = Modifier.weight(1f)
                )
                SnMetricTile(
                    title = "Available RAM",
                    value = m?.let { "${it.ramAvailableMb} MB" } ?: "—",
                    subtitle = m?.let { "${it.ramUsedMb}/${it.ramTotalMb} MB used" },
                    icon = Icons.Filled.Memory,
                    accent = CyberCyan,
                    progress = m?.takeIf { it.ramTotalMb > 0 }?.let { it.ramUsedMb.toFloat() / it.ramTotalMb.toFloat() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SnMetricTile(
                    title = "Available Disk",
                    value = m?.let { "${"%.1f".format(it.diskAvailableGb)} GB" } ?: "—",
                    subtitle = m?.let { "${"%.1f".format(it.diskUsedGb)}/${"%.1f".format(it.diskTotalGb)} GB used" },
                    icon = Icons.Filled.Storage,
                    accent = EmeraldMint,
                    progress = m?.takeIf { it.diskTotalGb > 0 }?.let { (it.diskUsedGb / it.diskTotalGb).toFloat() },
                    modifier = Modifier.weight(1f)
                )
                SnMetricTile(
                    title = "Network Traffic",
                    value = m?.let { "↓${it.networkRxKb} KB" } ?: "—",
                    subtitle = m?.let { "↑${it.networkTxKb} KB" },
                    icon = Icons.Filled.NetworkCheck,
                    accent = RealmeAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SnCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoRow("Emulator Status", m?.emulatorStatus ?: "—")
                    InfoRow("Android Boot Status", m?.bootStatus ?: "—")
                    InfoRow("Device Uptime", formatUptime(m?.uptimeSeconds ?: 0L))
                    InfoRow("Root Status", m?.rootStatus ?: "—")
                    InfoRow("Updated At", m?.timestamp?.ifBlank { "—" } ?: "—")
                }
            }
        }
    }
}

@Composable
fun SnDeviceSettingsScreen(
    state: SnUiState,
    onSave: (DeviceSettingsUpdate) -> Unit,
    onRestart: () -> Unit,
    onShutdown: () -> Unit,
    onLogout: () -> Unit
) {
    val info = state.deviceInfo
    var deviceName by remember(info?.deviceName) { mutableStateOf(info?.deviceName ?: "SN Pixel Cloud") }
    var resolution by remember(info?.resolution) { mutableStateOf(info?.resolution.orEmpty()) }
    var densityText by remember(info?.densityDpi) { mutableStateOf(info?.densityDpi?.takeIf { it > 0 }?.toString().orEmpty()) }
    var orientation by remember(info?.orientation) { mutableStateOf(info?.orientation ?: "portrait") }
    var ramText by remember(info?.ramMb) { mutableStateOf(info?.ramMb?.takeIf { it > 0 }?.toString().orEmpty()) }
    var cpuText by remember(info?.cpuCores) { mutableStateOf(info?.cpuCores?.takeIf { it > 0 }?.toString().orEmpty()) }
    var storageText by remember(info?.storageGb) { mutableStateOf(info?.storageGb?.takeIf { it > 0 }?.toString().orEmpty()) }

    LaunchedEffect(info) {
        if (info != null) {
            deviceName = info.deviceName
            resolution = info.resolution
            densityText = info.densityDpi.takeIf { it > 0 }?.toString().orEmpty()
            orientation = info.orientation
            ramText = info.ramMb.takeIf { it > 0 }?.toString().orEmpty()
            cpuText = info.cpuCores.takeIf { it > 0 }?.toString().orEmpty()
            storageText = info.storageGb.takeIf { it > 0 }?.toString().orEmpty()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Device Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "Server: ${state.serverUrl.ifBlank { "Not configured" }}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }

        item {
            SnCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = deviceName,
                        onValueChange = { deviceName = it },
                        label = { Text("Device Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = resolution,
                        onValueChange = { resolution = it },
                        label = { Text("Screen Resolution (e.g. 1080x2400)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = densityText,
                        onValueChange = { densityText = it },
                        label = { Text("Screen Density (DPI)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = orientation,
                        onValueChange = { orientation = it },
                        label = { Text("Orientation (portrait / landscape)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ramText,
                            onValueChange = { ramText = it },
                            label = { Text("RAM (MB)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cpuText,
                            onValueChange = { cpuText = it },
                            label = { Text("CPU Cores") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = storageText,
                        onValueChange = { storageText = it },
                        label = { Text("Storage Allocation (GB)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSave(
                                DeviceSettingsUpdate(
                                    deviceName = deviceName.trim().ifBlank { null },
                                    resolution = resolution.trim().ifBlank { null },
                                    densityDpi = densityText.toIntOrNull(),
                                    orientation = orientation.trim().ifBlank { null },
                                    ramMb = ramText.toIntOrNull(),
                                    cpuCores = cpuText.toIntOrNull(),
                                    storageGb = storageText.toIntOrNull()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply Settings on Server", color = Color.White)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRestart,
                    border = BorderStroke(1.dp, RealmeAmber.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restart", color = RealmeAmber)
                }
                OutlinedButton(
                    onClick = onShutdown,
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Shutdown", color = ErrorRed)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, ObsidianCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = Color.White)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
    }
}
