package com.example.platform.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.local.ui.GlowCard
import com.example.local.ui.LocalMetricBox
import com.example.local.ui.LocalPillBadge
import com.example.platform.ComputeCapacity
import com.example.platform.CreatePhoneSpec
import com.example.platform.PlatformUiState
import com.example.platform.VirtualPhoneRecord
import com.example.platform.VirtualPhoneState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueGlow
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

@Composable
fun PlatformManagerScreen(
    state: PlatformUiState,
    onConnect: (url: String, username: String, password: String) -> Unit,
    onDisconnect: () -> Unit,
    onRefresh: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenPhone: (String) -> Unit,
    onStart: (String) -> Unit,
    onStop: (String) -> Unit,
    onRestart: (String) -> Unit,
    onVerifyRoot: (String) -> Unit,
    onClone: (String, String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onOpenLocalTools: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<VirtualPhoneRecord?>(null) }
    var pendingRename by remember { mutableStateOf<VirtualPhoneRecord?>(null) }
    var pendingClone by remember { mutableStateOf<VirtualPhoneRecord?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ManagerHeader(
                    connected = state.isProviderConnected,
                    ownerUsername = state.ownerUsername,
                    isBusy = state.isBusy,
                    onRefresh = onRefresh,
                    onCreate = onOpenCreate,
                    onDisconnect = onDisconnect
                )
            }

            if (state.isBusy && !state.busyMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = ElectricBlue.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = CyberCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.busyMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            if (!state.isProviderConnected) {
                item {
                    ProviderSetupCard(
                        initialUrl = state.providerUrl,
                        isBusy = state.isBusy,
                        onConnect = onConnect,
                        onOpenLocalTools = onOpenLocalTools
                    )
                }
            } else {
                state.capacity?.let { cap ->
                    item { CapacityOverviewCard(capacity = cap) }
                }

                if (state.devices.isEmpty()) {
                    item {
                        EmptyDevicesCard(onCreate = onOpenCreate)
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Virtual Android Phones (${state.devices.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            TextButton(
                                onClick = onOpenCreate,
                                modifier = Modifier.testTag("manager_new_phone_inline")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New Phone", color = CyberCyan)
                            }
                        }
                    }

                    items(state.devices, key = { it.id }) { device ->
                        VirtualPhoneCard(
                            device = device,
                            onOpen = { onOpenPhone(device.id) },
                            onStart = { onStart(device.id) },
                            onStop = { onStop(device.id) },
                            onRestart = { onRestart(device.id) },
                            onVerifyRoot = { onVerifyRoot(device.id) },
                            onClone = { pendingClone = device },
                            onRename = { pendingRename = device },
                            onDelete = { pendingDelete = device }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = ObsidianSurface,
            title = { Text("Delete virtual phone?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This permanently removes \"${target.name}\" and its virtual disk on the compute provider. This cannot be undone.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    modifier = Modifier.testTag("confirm_delete_device_button")
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    pendingRename?.let { target ->
        NameInputDialog(
            title = "Rename Device",
            initialName = target.name,
            confirmLabel = "Save",
            onDismiss = { pendingRename = null },
            onConfirm = { newName ->
                onRename(target.id, newName)
                pendingRename = null
            }
        )
    }

    pendingClone?.let { target ->
        NameInputDialog(
            title = "Clone Device",
            initialName = "${target.name} Copy",
            confirmLabel = "Clone",
            onDismiss = { pendingClone = null },
            onConfirm = { newName ->
                onClone(target.id, newName)
                pendingClone = null
            }
        )
    }
}

@Composable
private fun ManagerHeader(
    connected: Boolean,
    ownerUsername: String?,
    isBusy: Boolean,
    onRefresh: () -> Unit,
    onCreate: () -> Unit,
    onDisconnect: () -> Unit
) {
    GlowCard(glowEnabled = true, accent = if (connected) CyberCyan else ElectricBlueBright) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(ElectricBlue, CyberCyan))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = "SN Cloud Phone",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "SN CLOUD PHONE",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (connected) "Provider: ${ownerUsername ?: "owner"}" else "Multi-Device Virtual Android Platform",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                LocalPillBadge(
                    text = if (connected) "CONNECTED" else "NO PROVIDER",
                    color = if (connected) EmeraldMint else RealmeAmber
                )
            }

            if (connected) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCreate,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("create_phone_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create Phone", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRefresh,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier.testTag("refresh_devices_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = CyberCyan, modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = onDisconnect,
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("disconnect_provider_button")
                    ) {
                        Icon(Icons.Filled.CloudOff, contentDescription = "Disconnect", tint = ErrorRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderSetupCard(
    initialUrl: String,
    isBusy: Boolean,
    onConnect: (url: String, username: String, password: String) -> Unit,
    onOpenLocalTools: () -> Unit
) {
    var serverUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricBlueBright,
        unfocusedBorderColor = ObsidianCardBorder,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = CyberCyan,
        unfocusedLabelColor = TextSecondary,
        cursorColor = CyberCyan
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlowCard(accent = RealmeAmber) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.CloudOff, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(22.dp))
                    Text(
                        text = "Compute Provider Required",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Text(
                    text = "Real virtual Android 12/13/14 instances require a Linux KVM virtualization server running the SN Cloud Phone backend. This app never fakes online devices, screenshots, root access, or CPU/RAM metrics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedButton(
                    onClick = onOpenLocalTools,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_local_tools_button")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use Local Android Tools (No VPS)", color = CyberCyan)
                }
            }
        }

        GlowCard(accent = ElectricBlueBright) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Cloud, contentDescription = null, tint = ElectricBlueGlow, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Connect KVM Compute Provider",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Provider HTTPS URL") },
                    placeholder = { Text("https://cloud.yourdomain.com") },
                    singleLine = true,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("provider_url_input")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Owner Username") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("provider_username_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Owner Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("provider_password_input")
                )

                Text(
                    text = "Credentials are sent over HTTPS directly to your server. Your session token is stored strictly in memory and cleared on disconnect.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )

                Button(
                    onClick = { onConnect(serverUrl, username, password) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("connect_provider_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign In & Connect", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CapacityOverviewCard(capacity: ComputeCapacity) {
    val usedRamMb = (capacity.hostRamTotalMb - capacity.hostRamAvailableMb).coerceAtLeast(0L)
    val ramProgress = if (capacity.hostRamTotalMb > 0) usedRamMb.toFloat() / capacity.hostRamTotalMb.toFloat() else 0f
    val usedDiskGb = (capacity.hostDiskTotalGb - capacity.hostDiskAvailableGb).coerceAtLeast(0.0)
    val diskProgress = if (capacity.hostDiskTotalGb > 0) (usedDiskGb / capacity.hostDiskTotalGb).toFloat() else 0f

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Host Compute Capacity",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            LocalPillBadge(
                text = if (capacity.kvmAvailable) "KVM READY" else "KVM MISSING",
                color = if (capacity.kvmAvailable) EmeraldMint else ErrorRed
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LocalMetricBox(
                title = "RAM Free",
                value = "${capacity.hostRamAvailableMb / 1024} GB",
                subtitle = "of ${capacity.hostRamTotalMb / 1024} GB",
                icon = Icons.Filled.Memory,
                accent = CyberCyan,
                progress = ramProgress,
                compact = true,
                modifier = Modifier.weight(1f)
            )
            LocalMetricBox(
                title = "Disk Free",
                value = "${"%.0f".format(capacity.hostDiskAvailableGb)} GB",
                subtitle = "${capacity.hostCpuCores} vCPU host",
                icon = Icons.Filled.Storage,
                accent = ElectricBlueBright,
                progress = diskProgress,
                compact = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EmptyDevicesCard(onCreate: () -> Unit) {
    GlowCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(40.dp))
            Text(
                text = "No Virtual Phones Yet",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "Create an independent Android 12, 13, or 14 virtual device backed by your connected KVM host.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Button(
                onClick = onCreate,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.testTag("empty_create_phone_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Create New Phone")
            }
        }
    }
}

@Composable
private fun VirtualPhoneCard(
    device: VirtualPhoneRecord,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onVerifyRoot: () -> Unit,
    onClone: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val stateColor = when (device.status) {
        VirtualPhoneState.ONLINE -> EmeraldMint
        VirtualPhoneState.STARTING, VirtualPhoneState.STOPPING -> RealmeAmber
        VirtualPhoneState.ERROR -> ErrorRed
        VirtualPhoneState.OFFLINE -> TextSecondary
    }
    val isOnline = device.status == VirtualPhoneState.ONLINE
    val isTransitioning = device.status == VirtualPhoneState.STARTING || device.status == VirtualPhoneState.STOPPING

    GlowCard(glowEnabled = isOnline, accent = if (isOnline) EmeraldMint else ElectricBlueBright) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(stateColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = device.name, tint = stateColor, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${device.androidVersion} • ${device.resolution} • ${device.densityDpi}dpi",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                LocalPillBadge(text = device.status.label, color = stateColor)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecTag("${device.ramMb / 1024} GB RAM")
                SpecTag("${device.cpuCores} vCPU")
                SpecTag("${device.storageGb} GB Disk")
                if (device.rootVerified) {
                    SpecTag("ROOT uid=0", accent = EmeraldMint)
                } else if (device.rootEnabled) {
                    SpecTag("Root Config", accent = RealmeAmber)
                }
            }

            if (isOnline) {
                Text(
                    text = "CPU ${"%.1f".format(device.cpuPercent)}% • RAM ${device.ramUsedMb}/${device.ramMb} MB • Net: ${device.networkStatus}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }

            if (!device.errorDetail.isNullOrBlank()) {
                Text(
                    text = device.errorDetail,
                    style = MaterialTheme.typography.labelSmall,
                    color = ErrorRed
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpen,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOnline) ElectricBlue else ObsidianSurfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_phone_${device.id}")
                ) {
                    Text(if (isOnline) "Open Phone" else "Inspect Shell", maxLines = 1)
                }

                if (isOnline) {
                    OutlinedButton(
                        onClick = onStop,
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("stop_phone_${device.id}")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = ErrorRed, modifier = Modifier.size(18.dp))
                    }
                    OutlinedButton(
                        onClick = onRestart,
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier.testTag("restart_phone_${device.id}")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = "Restart", tint = CyberCyan, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = onStart,
                        enabled = !isTransitioning,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("start_phone_${device.id}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Start", tint = EmeraldMint, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Start", color = EmeraldMint)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onVerifyRoot,
                    enabled = isOnline,
                    modifier = Modifier.testTag("verify_root_${device.id}")
                ) {
                    Icon(
                        Icons.Filled.VerifiedUser,
                        contentDescription = "Verify Root",
                        tint = if (isOnline) CyberCyan else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Check Root", color = if (isOnline) CyberCyan else TextSecondary)
                }
                Row {
                    IconButton(onClick = onRename, modifier = Modifier.testTag("rename_phone_${device.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Rename", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onClone, modifier = Modifier.testTag("clone_phone_${device.id}")) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Clone", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_phone_${device.id}")) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecTag(text: String, accent: Color = TextSecondary) {
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun CreateCloudPhoneScreen(
    capacity: ComputeCapacity?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCreate: (CreatePhoneSpec) -> Unit
) {
    var name by remember { mutableStateOf("SN Pixel 14") }
    var androidVersion by remember { mutableStateOf("Android 14") }
    var ramMb by remember { mutableIntStateOf(4096) }
    var cpuCores by remember { mutableIntStateOf(4) }
    var storageGb by remember { mutableIntStateOf(32) }
    var resolution by remember { mutableStateOf("1080x2400") }
    var densityDpi by remember { mutableIntStateOf(420) }
    var rootEnabled by remember { mutableStateOf(true) }
    var magiskEnabled by remember { mutableStateOf(false) }
    var wallpaperKey by remember { mutableStateOf("ocean_dark") }

    val androidVersions = capacity?.supportedAndroidVersions?.takeIf { it.isNotEmpty() }
        ?: listOf("Android 12", "Android 13", "Android 14")
    val resolutions = capacity?.supportedResolutions?.takeIf { it.isNotEmpty() }
        ?: listOf("720x1600", "1080x2400", "1440x3120")
    val densities = capacity?.supportedDensities?.takeIf { it.isNotEmpty() }
        ?: listOf(320, 420, 480)
    val maxRam = capacity?.hostRamAvailableMb?.toInt()?.coerceAtLeast(2048) ?: 8192
    val ramOptions = listOf(2048, 4096, 6144, 8192).filter { it <= maxRam }.ifEmpty { listOf(2048) }
    val maxCpu = capacity?.hostCpuCores?.coerceAtLeast(2) ?: 8
    val cpuOptions = listOf(2, 4, 6, 8).filter { it <= maxCpu }.ifEmpty { listOf(2) }
    val storageOptions = listOf(16, 32, 64, 128)
    val wallpapers = listOf("ocean_dark" to "Ocean Dark", "midnight_blue" to "Midnight Blue", "electric_grid" to "Electric Grid")

    val canAffordRam = capacity == null || ramMb <= capacity.hostRamAvailableMb
    val canAffordDisk = capacity == null || storageGb <= capacity.hostDiskAvailableGb

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("create_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Create New Cloud Phone",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        GlowCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Device Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlueBright,
                        unfocusedBorderColor = ObsidianCardBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = CyberCyan,
                        unfocusedLabelColor = TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_device_name_input")
                )

                ChipSelectorRow(
                    title = "Android Version",
                    options = androidVersions,
                    selected = androidVersion,
                    onSelect = { androidVersion = it }
                )

                ChipSelectorRow(
                    title = "RAM Allocation",
                    options = ramOptions.map { "${it / 1024} GB" },
                    selected = "${ramMb / 1024} GB",
                    onSelect = { label -> ramMb = label.substringBefore(" ").toInt() * 1024 }
                )

                ChipSelectorRow(
                    title = "CPU Cores",
                    options = cpuOptions.map { "$it vCPU" },
                    selected = "$cpuCores vCPU",
                    onSelect = { label -> cpuCores = label.substringBefore(" ").toInt() }
                )

                ChipSelectorRow(
                    title = "Storage Disk",
                    options = storageOptions.map { "$it GB" },
                    selected = "$storageGb GB",
                    onSelect = { label -> storageGb = label.substringBefore(" ").toInt() }
                )

                ChipSelectorRow(
                    title = "Screen Resolution",
                    options = resolutions,
                    selected = resolution,
                    onSelect = { resolution = it }
                )

                ChipSelectorRow(
                    title = "Pixel Density",
                    options = densities.map { "$it dpi" },
                    selected = "$densityDpi dpi",
                    onSelect = { label -> densityDpi = label.substringBefore(" ").toInt() }
                )

                ChipSelectorRow(
                    title = "Default Wallpaper",
                    options = wallpapers.map { it.second },
                    selected = wallpapers.firstOrNull { it.first == wallpaperKey }?.second ?: "Ocean Dark",
                    onSelect = { chosen ->
                        wallpaperKey = wallpapers.firstOrNull { it.second == chosen }?.first ?: "ocean_dark"
                    }
                )
            }
        }

        GlowCard(accent = if (rootEnabled) EmeraldMint else ObsidianCardBorder) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Enable Root (su / userdebug)", color = Color.White, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                            Text("Requires compatible rooted image on host", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Switch(
                        checked = rootEnabled,
                        onCheckedChange = {
                            rootEnabled = it
                            if (!it) magiskEnabled = false
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldMint)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Magisk-Compatible Patch", color = Color.White, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        Text("Host must supply verified Magisk image; never simulated", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(
                        checked = magiskEnabled,
                        enabled = rootEnabled,
                        onCheckedChange = { magiskEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricBlueBright)
                    )
                }
            }
        }

        GlowCard(accent = CyberCyan) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Estimated Resource Requirement", color = Color.White, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    text = "$androidVersion • ${ramMb / 1024} GB RAM • $cpuCores vCPU • $storageGb GB virtual disk • $resolution @ ${densityDpi}dpi",
                    color = CyberCyan,
                    style = MaterialTheme.typography.bodySmall
                )
                if (!canAffordRam || !canAffordDisk) {
                    Text(
                        text = "Warning: Selected RAM or disk exceeds available capacity on your connected host.",
                        color = ErrorRed,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Button(
            onClick = {
                onCreate(
                    CreatePhoneSpec(
                        name = name.trim().ifBlank { "SN Cloud Phone" },
                        androidVersion = androidVersion,
                        ramMb = ramMb,
                        cpuCores = cpuCores,
                        storageGb = storageGb,
                        resolution = resolution,
                        densityDpi = densityDpi,
                        rootEnabled = rootEnabled,
                        magiskEnabled = magiskEnabled,
                        wallpaperKey = wallpaperKey
                    )
                )
            },
            enabled = !isBusy && name.isNotBlank() && canAffordRam && canAffordDisk,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_create_phone_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Text("Provision Virtual Phone", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ChipSelectorRow(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = { Text(option, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.25f),
                        selectedLabelColor = CyberCyan,
                        containerColor = ObsidianSurfaceVariant,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = ObsidianCardBorder,
                        selectedBorderColor = CyberCyan
                    )
                )
            }
        }
    }
}

@Composable
private fun NameInputDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text("Device Name") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlueBright,
                    unfocusedBorderColor = ObsidianCardBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text.trim()) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
