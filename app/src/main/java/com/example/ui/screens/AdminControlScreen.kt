package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccessMode
import com.example.data.model.AppConfigDoc
import com.example.data.model.DeviceKeyDoc
import com.example.data.model.KeyApprovalStatus
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextSecondary

@Composable
fun AdminControlScreen(
    adminEmail: String,
    appConfig: AppConfigDoc,
    deviceKeys: List<DeviceKeyDoc>,
    onUpdateAppConfig: (AppAccessMode, String, String, String) -> Unit,
    onApproveKey: (String) -> Unit,
    onRevokeKey: (String) -> Unit,
    onDeleteKey: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var statusMessageInput by remember(appConfig.statusMessage) { mutableStateOf(appConfig.statusMessage) }
    var telegramInput by remember(appConfig.telegramUsername) { mutableStateOf(appConfig.telegramUsername) }
    var versionInput by remember(appConfig.minVersion) { mutableStateOf(appConfig.minVersion) }
    var keySearch by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<KeyApprovalStatus?>(null) }

    LaunchedEffect(appConfig) {
        statusMessageInput = appConfig.statusMessage
        telegramInput = appConfig.telegramUsername
        versionInput = appConfig.minVersion
    }

    val currentMode = appConfig.resolvedMode()
    val pendingCount = deviceKeys.count { it.resolvedStatus() == KeyApprovalStatus.PENDING }
    val approvedCount = deviceKeys.count { it.resolvedStatus() == KeyApprovalStatus.APPROVED }
    val revokedCount = deviceKeys.count { it.resolvedStatus() == KeyApprovalStatus.REVOKED }

    val filteredKeys = remember(deviceKeys, keySearch, statusFilter) {
        deviceKeys.filter { item ->
            val matchesFilter = statusFilter == null || item.resolvedStatus() == statusFilter
            val q = keySearch.trim()
            val matchesSearch = q.isEmpty() ||
                item.effectiveKey().contains(q, ignoreCase = true) ||
                item.userName.contains(q, ignoreCase = true) ||
                item.userEmail.contains(q, ignoreCase = true) ||
                item.deviceModel.contains(q, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Admin Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianSurface,
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(AuroraPurple, NeonPink, CyberCyan))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    AuroraPurple.copy(alpha = 0.22f),
                                    CyberCyan.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AuroraPurple.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin",
                                tint = CyberCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Leader Admin Control",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = adminEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = InfinixGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(onClick = onSignOut) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign Out",
                            tint = NeonPink
                        )
                    }
                }
            }
        }

        // App ON / OFF / UPDATE Mode Controls
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Remote App Control (ON / OFF / Update)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Switch app access globally in real time for all users.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModeToggleCard(
                            title = "App ON",
                            subtitle = "Active",
                            icon = Icons.Filled.CheckCircle,
                            accent = InfinixGreen,
                            selected = currentMode == AppAccessMode.ACTIVE,
                            onClick = {
                                onUpdateAppConfig(
                                    AppAccessMode.ACTIVE,
                                    statusMessageInput,
                                    telegramInput,
                                    versionInput
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_mode_active")
                        )
                        ModeToggleCard(
                            title = "App OFF",
                            subtitle = "Lock All",
                            icon = Icons.Filled.PowerSettingsNew,
                            accent = ErrorRed,
                            selected = currentMode == AppAccessMode.OFF,
                            onClick = {
                                onUpdateAppConfig(
                                    AppAccessMode.OFF,
                                    statusMessageInput,
                                    telegramInput,
                                    versionInput
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_mode_off")
                        )
                        ModeToggleCard(
                            title = "Update",
                            subtitle = "Working",
                            icon = Icons.Filled.SystemUpdate,
                            accent = SolarGold,
                            selected = currentMode == AppAccessMode.MAINTENANCE,
                            onClick = {
                                onUpdateAppConfig(
                                    AppAccessMode.MAINTENANCE,
                                    statusMessageInput,
                                    telegramInput,
                                    versionInput
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_mode_maintenance")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = statusMessageInput,
                        onValueChange = { statusMessageInput = it.take(300) },
                        label = { Text("Update / Lock Screen Message") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = ObsidianCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = telegramInput,
                            onValueChange = { telegramInput = it.take(64) },
                            label = { Text("Telegram @Handle") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InfinixGreen,
                                unfocusedBorderColor = ObsidianCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = versionInput,
                            onValueChange = { versionInput = it.take(32) },
                            label = { Text("Version") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AuroraPurple,
                                unfocusedBorderColor = ObsidianCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onUpdateAppConfig(
                                currentMode,
                                statusMessageInput,
                                telegramInput,
                                versionInput
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Message & Handle", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Key Approval Stats & Filter Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyCountPill("Pending", pendingCount, RealmeAmber, Modifier.weight(1f))
                    KeyCountPill("Approved", approvedCount, InfinixGreen, Modifier.weight(1f))
                    KeyCountPill("Blocked", revokedCount, ErrorRed, Modifier.weight(1f))
                }

                OutlinedTextField(
                    value = keySearch,
                    onValueChange = { keySearch = it },
                    placeholder = { Text("Paste key (SKB-...) or search user/email") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyberCyan) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = ObsidianCardBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        null to "All (${deviceKeys.size})",
                        KeyApprovalStatus.PENDING to "Pending",
                        KeyApprovalStatus.APPROVED to "Approved",
                        KeyApprovalStatus.REVOKED to "Blocked"
                    ).forEach { (status, label) ->
                        val selected = statusFilter == status
                        val chipColor = when (status) {
                            KeyApprovalStatus.PENDING -> RealmeAmber
                            KeyApprovalStatus.APPROVED -> InfinixGreen
                            KeyApprovalStatus.REVOKED -> ErrorRed
                            null -> CyberCyan
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { statusFilter = status },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor.copy(alpha = 0.22f),
                                selectedLabelColor = chipColor,
                                containerColor = ObsidianSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        if (filteredKeys.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, ObsidianCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.VpnKey,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No user keys waiting yet",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "When another user installs and signs in, their unique Key appears here immediately for approval.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredKeys, key = { it.effectiveKey() }) { keyItem ->
                DeviceKeyAdminCard(
                    item = keyItem,
                    onCopy = { clipboard.setText(AnnotatedString(keyItem.effectiveKey())) },
                    onApprove = { onApproveKey(keyItem.effectiveKey()) },
                    onRevoke = { onRevokeKey(keyItem.effectiveKey()) },
                    onDelete = { onDeleteKey(keyItem.effectiveKey()) }
                )
            }
        }
    }
}

@Composable
private fun ModeToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else ObsidianSurfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else ObsidianCardBorder),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = if (selected) accent else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else TextSecondary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else TextSecondary
            )
        }
    }
}

@Composable
private fun KeyCountPill(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun DeviceKeyAdminCard(
    item: DeviceKeyDoc,
    onCopy: () -> Unit,
    onApprove: () -> Unit,
    onRevoke: () -> Unit,
    onDelete: () -> Unit
) {
    val status = item.resolvedStatus()
    val accent = when (status) {
        KeyApprovalStatus.PENDING -> RealmeAmber
        KeyApprovalStatus.APPROVED -> InfinixGreen
        KeyApprovalStatus.REVOKED -> ErrorRed
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.effectiveKey(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = "Copy Key",
                            tint = SkyAzure,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent)
                ) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${item.userName} • ${item.deviceModel}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            if (item.userEmail.isNotBlank()) {
                Text(
                    text = item.userEmail,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (status != KeyApprovalStatus.APPROVED) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldMint,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Approve", fontWeight = FontWeight.ExtraBold)
                    }
                }
                if (status != KeyApprovalStatus.REVOKED) {
                    OutlinedButton(
                        onClick = onRevoke,
                        border = BorderStroke(1.dp, ErrorRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Block", color = ErrorRed, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Key", tint = TextSecondary)
                }
            }
        }
    }
}
