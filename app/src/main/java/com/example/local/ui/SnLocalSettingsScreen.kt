package com.example.local.ui

import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.local.data.LocalActivityLogEntity
import com.example.local.data.SnLocalPreferences
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextSecondary

@Composable
fun SnLocalSettingsScreen(
    prefs: SnLocalPreferences,
    logs: List<LocalActivityLogEntity>,
    onSaveLabel: (String) -> Unit,
    onSetCompact: (Boolean) -> Unit,
    onSetGlow: (Boolean) -> Unit,
    onSetAutoRefresh: (Boolean) -> Unit,
    onSetShowSystemApps: (Boolean) -> Unit,
    onOpenSystemSetting: (String, String) -> Unit,
    onClearLogs: () -> Unit
) {
    var labelInput by remember(prefs.customDeviceLabel) { mutableStateOf(prefs.customDeviceLabel) }
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Settings & Local History",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "Saved offline using DataStore & Room Database",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan
            )
        }

        item {
            GlowCard(glowEnabled = prefs.blueGlowEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = labelInput,
                        onValueChange = { labelInput = it },
                        label = { Text("Custom Device Label (Dashboard)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveLabel(labelInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Label Offline", color = Color.White)
                    }
                    PrefToggleRow("Electric Blue Glow Borders", prefs.blueGlowEnabled, onSetGlow)
                    PrefToggleRow("Compact Dashboard Cards", prefs.compactDashboard, onSetCompact)
                    PrefToggleRow("Auto-refresh Hardware Metrics (5s)", prefs.autoRefreshMetrics, onSetAutoRefresh)
                    PrefToggleRow("Show System Apps in App Manager", prefs.showSystemApps, onSetShowSystemApps)
                }
            }
        }

        item {
            GlowCard(glowEnabled = false) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Host Android System Shortcuts (Leaves App)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onOpenSystemSetting(Settings.ACTION_SETTINGS, "Host Android Settings") },
                            border = BorderStroke(1.dp, ObsidianCardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = CyberCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Host System", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { onOpenSystemSetting(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "Install Unknown Apps") },
                            border = BorderStroke(1.dp, ObsidianCardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("APK Perm", color = CyberCyan)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Local Activity History (${logs.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                if (logs.isNotEmpty()) {
                    IconButton(onClick = { confirmClear = true }) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear history", tint = ErrorRed)
                    }
                }
            }
        }

        if (logs.isEmpty()) {
            item {
                GlowCard(glowEnabled = false) {
                    Text("No local activity recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                GlowCard(glowEnabled = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(log.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                            Text(
                                text = log.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (log.status.contains("OK") || log.status.contains("ACTIVE")) EmeraldMint else CyberCyan
                            )
                        }
                        Text("${log.category} • ${log.detail}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(formatTimestamp(log.timestampMs), style = MaterialTheme.typography.labelSmall, color = TextSecondary.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear Activity History?") },
            text = { Text("Delete all locally saved activity logs from Room Database?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        onClearLogs()
                        confirmClear = false
                    }
                ) { Text("Clear", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PrefToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
