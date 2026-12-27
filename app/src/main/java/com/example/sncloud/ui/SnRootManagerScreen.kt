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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sncloud.SnUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

@Composable
fun SnRootManagerScreen(
    state: SnUiState,
    onRefresh: () -> Unit,
    onVerifyRoot: () -> Unit,
    onTogglePermission: (String, Boolean) -> Unit
) {
    val root = state.rootStatus
    val verify = state.lastRootVerify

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CyberCyan)
                    Text(
                        text = "ROOT MANAGEMENT",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh root status", tint = ElectricBlueBright)
                }
            }
        }

        // Strict Root Verification Status Panel
        item {
            SnCard(
                borderColor = if (root?.rootActive == true) EmeraldMint.copy(alpha = 0.55f) else ObsidianCardBorder
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RootRow("Root Status", if (root?.rootActive == true) "ACTIVE" else "INACTIVE", root?.rootActive == true)
                    RootRow("Magisk Status", if (root?.magiskInstalled == true) "INSTALLED" else "NOT INSTALLED", root?.magiskInstalled == true)
                    RootRow("SU Binary", if (root?.suAvailable == true) "AVAILABLE" else "UNAVAILABLE", root?.suAvailable == true)
                    RootRow("Root Access", if (root?.rootAccessGranted == true) "GRANTED" else "DENIED", root?.rootAccessGranted == true)

                    Button(
                        onClick = onVerifyRoot,
                        enabled = state.actionInProgress == null,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sn_verify_root_button")
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verify Root (adb shell su -c id)", color = Color.White)
                    }

                    val output = verify?.rawOutput ?: root?.rawOutput
                    if (!output.isNullOrBlank()) {
                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ObsidianCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = verify?.command ?: "adb shell su -c id",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = CyberCyan
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = output,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = if (output.contains("uid=0(root)")) EmeraldMint else RealmeAmber
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Root displays ACTIVE only when the backend executes `adb shell su -c id` and receives `uid=0(root)`.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Root Permission Manager
        item {
            Text(
                text = "Root Permission Manager (${state.rootPermissions.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
        }

        if (state.rootPermissions.isEmpty()) {
            item {
                SnCard {
                    Text(
                        text = "No apps registered for root authorization yet. Apps requesting superuser access will appear here once synced from the VPS backend.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.rootPermissions, key = { it.packageName }) { perm ->
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = perm.appName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = perm.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = perm.granted,
                            onCheckedChange = { checked -> onTogglePermission(perm.packageName, checked) }
                        )
                    }
                }
            }
        }

        // Root Operation Logs
        item {
            Text(
                text = "Root Operation Logs (${state.rootLogs.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
        }

        if (state.rootLogs.isEmpty()) {
            item {
                SnCard {
                    Text(
                        text = "No root verification or grant/revoke logs recorded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.rootLogs, key = { it.id }) { log ->
                SnCard {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = log.action,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CyberCyan
                            )
                            Text(
                                text = log.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (log.status.equals("OK", ignoreCase = true) || log.status.equals("VERIFIED", ignoreCase = true)) {
                                    EmeraldMint
                                } else {
                                    ErrorRed
                                }
                            )
                        }
                        if (log.target.isNotBlank()) {
                            Text(log.target, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                        Text(log.detail, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(log.timestamp, style = MaterialTheme.typography.labelSmall, color = TextSecondary.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

@Composable
private fun RootRow(label: String, value: String, active: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        SnStatusBadge(label = value, active = active)
    }
}
