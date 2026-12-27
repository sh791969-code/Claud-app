package com.example.platform.ui

import android.content.ClipboardManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.local.SnLocalViewModel
import com.example.local.ui.GlowCard
import com.example.local.ui.LocalFeedbackBanner
import com.example.local.ui.LocalPillBadge
import com.example.local.ui.SnLocalAppManagerScreen
import com.example.local.ui.SnLocalDeviceInfoScreen
import com.example.local.ui.SnLocalFileManagerScreen
import com.example.local.ui.SnLocalRootScreen
import com.example.local.ui.SnLocalSettingsScreen
import com.example.platform.PlatformSection
import com.example.platform.PlatformUiState
import com.example.platform.PlatformViewModel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

private enum class ToolsSubTab(val label: String) {
    DEVICE_INFO("Device Info"),
    ROOT_CHECK("Root Checker"),
    APPS("Apps"),
    FILES("Files"),
    CLIPBOARD("Clipboard")
}

@Composable
fun SnPlatformRoot(
    platformViewModel: PlatformViewModel,
    localViewModel: SnLocalViewModel
) {
    val state by platformViewModel.uiState.collectAsStateWithLifecycle()
    val localState by localViewModel.uiState.collectAsStateWithLifecycle()
    val prefs by localViewModel.preferences.collectAsStateWithLifecycle()
    val logs by localViewModel.activityLogs.collectAsStateWithLifecycle()
    val savedFolders by localViewModel.savedFolders.collectAsStateWithLifecycle()
    val pinnedApps by localViewModel.pinnedApps.collectAsStateWithLifecycle()

    var activeTool by remember { mutableStateOf(ToolsSubTab.DEVICE_INFO) }

    when {
        state.isPhoneFullscreen && state.activeSection == PlatformSection.PHONE_VIEW -> {
            BackHandler { platformViewModel.setPhoneFullscreen(false) }
        }
        state.showCreateScreen -> {
            BackHandler { platformViewModel.openCreateScreen(false) }
        }
        state.activeSection != PlatformSection.MANAGER -> {
            BackHandler { platformViewModel.selectSection(PlatformSection.MANAGER) }
        }
    }

    val openToolsWith: (ToolsSubTab) -> Unit = { tab ->
        activeTool = tab
        platformViewModel.setPhoneFullscreen(false)
        platformViewModel.selectSection(PlatformSection.TOOLS)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp
        val hideChrome = state.isPhoneFullscreen && state.activeSection == PlatformSection.PHONE_VIEW

        if (hideChrome) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                PlatformContent(
                    state = state,
                    localState = localState,
                    prefs = prefs,
                    logs = logs,
                    savedFolders = savedFolders,
                    pinnedApps = pinnedApps,
                    activeTool = activeTool,
                    onSelectTool = { activeTool = it },
                    platformViewModel = platformViewModel,
                    localViewModel = localViewModel,
                    onOpenTools = openToolsWith
                )
            }
        } else if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(containerColor = ObsidianSurface, modifier = Modifier.fillMaxHeight()) {
                    PlatformSection.entries.forEach { section ->
                        NavigationRailItem(
                            selected = state.activeSection == section,
                            onClick = { platformViewModel.selectSection(section) },
                            icon = { Icon(sectionIcon(section), contentDescription = section.label) },
                            label = { Text(section.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ElectricBlueBright,
                                selectedTextColor = ElectricBlueBright,
                                indicatorColor = ObsidianSurfaceVariant,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    LocalFeedbackBanner(
                        message = state.bannerMessage ?: localState.bannerMessage,
                        isError = if (state.bannerMessage != null) state.bannerIsError else localState.bannerIsError,
                        onDismiss = {
                            platformViewModel.clearBanner()
                            localViewModel.clearBanner()
                        }
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        PlatformContent(
                            state = state,
                            localState = localState,
                            prefs = prefs,
                            logs = logs,
                            savedFolders = savedFolders,
                            pinnedApps = pinnedApps,
                            activeTool = activeTool,
                            onSelectTool = { activeTool = it },
                            platformViewModel = platformViewModel,
                            localViewModel = localViewModel,
                            onOpenTools = openToolsWith
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = ObsidianSurface) {
                        PlatformSection.entries.forEach { section ->
                            NavigationBarItem(
                                selected = state.activeSection == section,
                                onClick = { platformViewModel.selectSection(section) },
                                icon = { Icon(sectionIcon(section), contentDescription = section.label) },
                                label = { Text(section.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlueBright,
                                    selectedTextColor = ElectricBlueBright,
                                    indicatorColor = ObsidianSurfaceVariant,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("tab_${section.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LocalFeedbackBanner(
                        message = state.bannerMessage ?: localState.bannerMessage,
                        isError = if (state.bannerMessage != null) state.bannerIsError else localState.bannerIsError,
                        onDismiss = {
                            platformViewModel.clearBanner()
                            localViewModel.clearBanner()
                        }
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        PlatformContent(
                            state = state,
                            localState = localState,
                            prefs = prefs,
                            logs = logs,
                            savedFolders = savedFolders,
                            pinnedApps = pinnedApps,
                            activeTool = activeTool,
                            onSelectTool = { activeTool = it },
                            platformViewModel = platformViewModel,
                            localViewModel = localViewModel,
                            onOpenTools = openToolsWith
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformContent(
    state: PlatformUiState,
    localState: com.example.local.SnLocalUiState,
    prefs: com.example.local.data.SnLocalPreferences,
    logs: List<com.example.local.data.LocalActivityLogEntity>,
    savedFolders: List<com.example.local.data.SavedSafFolderEntity>,
    pinnedApps: List<com.example.local.data.PinnedLocalAppEntity>,
    activeTool: ToolsSubTab,
    onSelectTool: (ToolsSubTab) -> Unit,
    platformViewModel: PlatformViewModel,
    localViewModel: SnLocalViewModel,
    onOpenTools: (ToolsSubTab) -> Unit
) {
    if (state.showCreateScreen && state.activeSection == PlatformSection.MANAGER) {
        CreateCloudPhoneScreen(
            capacity = state.capacity,
            isBusy = state.isBusy,
            onBack = { platformViewModel.openCreateScreen(false) },
            onCreate = platformViewModel::createDevice
        )
        return
    }

    Crossfade(targetState = state.activeSection, label = "sn_platform_section") { section ->
        when (section) {
            PlatformSection.MANAGER -> PlatformManagerScreen(
                state = state,
                onConnect = platformViewModel::connectProvider,
                onDisconnect = platformViewModel::disconnectProvider,
                onRefresh = platformViewModel::refreshDevicesAndCapacity,
                onOpenCreate = { platformViewModel.openCreateScreen(true) },
                onOpenPhone = platformViewModel::openPhone,
                onStart = platformViewModel::startDevice,
                onStop = platformViewModel::stopDevice,
                onRestart = platformViewModel::restartDevice,
                onVerifyRoot = platformViewModel::verifyRoot,
                onClone = platformViewModel::cloneDevice,
                onRename = platformViewModel::renameDevice,
                onDelete = platformViewModel::deleteDevice,
                onOpenLocalTools = { onOpenTools(ToolsSubTab.DEVICE_INFO) }
            )

            PlatformSection.PHONE_VIEW -> PlatformPhoneShellScreen(
                device = state.activeDevice,
                isProviderConnected = state.isProviderConnected,
                batteryPercent = localState.telemetry?.battery?.percent ?: 0,
                networkLabel = localState.telemetry?.network?.transportLabel ?: "Offline",
                isFullscreen = state.isPhoneFullscreen,
                onToggleFullscreen = { platformViewModel.setPhoneFullscreen(!state.isPhoneFullscreen) },
                onStartDevice = platformViewModel::startDevice,
                onSendInput = platformViewModel::sendRemoteInput,
                onOpenManager = {
                    platformViewModel.setPhoneFullscreen(false)
                    platformViewModel.selectSection(PlatformSection.MANAGER)
                },
                onOpenTools = { onOpenTools(ToolsSubTab.DEVICE_INFO) },
                onOpenFiles = { onOpenTools(ToolsSubTab.FILES) },
                onOpenSettings = {
                    platformViewModel.setPhoneFullscreen(false)
                    platformViewModel.selectSection(PlatformSection.SETTINGS)
                }
            )

            PlatformSection.TOOLS -> Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianSurface)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToolsSubTab.entries.forEach { tab ->
                        val selected = tab == activeTool
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTool(tab) },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.25f),
                                selectedLabelColor = CyberCyan,
                                containerColor = ObsidianSurfaceVariant,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ObsidianCardBorder,
                                selectedBorderColor = CyberCyan
                            ),
                            modifier = Modifier.testTag("tool_tab_${tab.name.lowercase()}")
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    when (activeTool) {
                        ToolsSubTab.DEVICE_INFO -> SnLocalDeviceInfoScreen(
                            state = localState,
                            glowEnabled = prefs.blueGlowEnabled,
                            onRefresh = localViewModel::refreshTelemetry
                        )
                        ToolsSubTab.ROOT_CHECK -> SnLocalRootScreen(
                            state = localState,
                            glowEnabled = prefs.blueGlowEnabled,
                            onPassiveRefresh = localViewModel::inspectRootPassively,
                            onVerifyRoot = localViewModel::verifyRootExplicitly
                        )
                        ToolsSubTab.APPS -> SnLocalAppManagerScreen(
                            state = localState,
                            showSystemApps = prefs.showSystemApps,
                            pinnedApps = pinnedApps,
                            onToggleSystemApps = localViewModel::setShowSystemApps,
                            onRefresh = { localViewModel.refreshInstalledApps(prefs.showSystemApps) },
                            onLaunch = localViewModel::launchLocalApp,
                            onOpenPermissions = localViewModel::openAppPermissions,
                            onTogglePin = localViewModel::togglePinApp,
                            onUninstall = localViewModel::requestUninstall,
                            onInstallApk = { uri -> localViewModel.installApkFromUri(uri) }
                        )
                        ToolsSubTab.FILES -> SnLocalFileManagerScreen(
                            state = localState,
                            savedFolders = savedFolders,
                            glowEnabled = prefs.blueGlowEnabled,
                            onFolderPicked = localViewModel::onFolderPicked,
                            onOpenSavedFolder = { f -> localViewModel.openSavedTree(Uri.parse(f.uriString), f.displayName) },
                            onRemoveSavedFolder = localViewModel::removeSavedFolder,
                            onOpenSubfolder = localViewModel::openSafFolder,
                            onNavigateUp = localViewModel::navigateSafUp,
                            onRefresh = localViewModel::refreshCurrentSafFolder,
                            onCreateFolder = localViewModel::createSafFolder,
                            onStageClipboard = localViewModel::stageFileClipboard,
                            onClearClipboard = localViewModel::clearFileClipboard,
                            onPasteHere = localViewModel::pasteClipboardHere,
                            onRenameEntry = localViewModel::renameSafEntry,
                            onDeleteEntry = localViewModel::deleteSafEntry,
                            onShareFile = localViewModel::shareSafFile,
                            onOpenFile = localViewModel::openSafFile,
                            onInstallApkPicker = { uri -> localViewModel.installApkFromUri(uri) }
                        )
                        ToolsSubTab.CLIPBOARD -> ClipboardSyncTool(
                            activeDevice = state.activeDevice,
                            onSendClipboard = { text ->
                                val id = state.activeDevice?.id ?: return@ClipboardSyncTool
                                platformViewModel.sendRemoteInput(id, "text", text = text)
                            }
                        )
                    }
                }
            }

            PlatformSection.SETTINGS -> Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    ProviderStatusBannerCard(
                        state = state,
                        onOpenManager = { platformViewModel.selectSection(PlatformSection.MANAGER) },
                        onDisconnect = platformViewModel::disconnectProvider
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    SnLocalSettingsScreen(
                        prefs = prefs,
                        logs = logs,
                        onSaveLabel = localViewModel::updateDeviceLabel,
                        onSetCompact = localViewModel::setCompactDashboard,
                        onSetGlow = localViewModel::setBlueGlowEnabled,
                        onSetAutoRefresh = localViewModel::setAutoRefreshMetrics,
                        onSetShowSystemApps = localViewModel::setShowSystemApps,
                        onOpenSystemSetting = localViewModel::openSystemSetting,
                        onClearLogs = localViewModel::clearActivityLogs
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderStatusBannerCard(
    state: PlatformUiState,
    onOpenManager: () -> Unit,
    onDisconnect: () -> Unit
) {
    GlowCard(accent = if (state.isProviderConnected) EmeraldMint else RealmeAmber) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (state.isProviderConnected) "Remote KVM Provider" else "No Remote Provider",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = if (state.isProviderConnected) state.providerUrl else "Connect a server to run virtual phones.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            if (state.isProviderConnected) {
                OutlinedButton(
                    onClick = onDisconnect,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Filled.CloudOff, contentDescription = "Disconnect", tint = ErrorRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sign Out", color = ErrorRed)
                }
            } else {
                Button(
                    onClick = onOpenManager,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Connect")
                }
            }
        }
    }
}

@Composable
private fun ClipboardSyncTool(
    activeDevice: com.example.platform.VirtualPhoneRecord?,
    onSendClipboard: (String) -> Unit
) {
    val context = LocalContext.current
    var clipboardText by remember { mutableStateOf("") }
    val isLive = activeDevice != null && activeDevice.status == com.example.platform.VirtualPhoneState.ONLINE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlowCard(accent = CyberCyan) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
                        Text("Clipboard Bridge", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    LocalPillBadge(
                        text = if (isLive) "LIVE" else "OFFLINE",
                        color = if (isLive) EmeraldMint else RealmeAmber
                    )
                }

                Text(
                    text = if (isLive) {
                        "Send text directly to ${activeDevice?.name} via your authenticated provider connection."
                    } else {
                        "Start a virtual phone on a connected KVM provider to push clipboard text remotely."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = clipboardText,
                    onValueChange = { clipboardText = it },
                    label = { Text("Text to send") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlueBright,
                        unfocusedBorderColor = ObsidianCardBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("clipboard_bridge_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clip = context.getSystemService(ClipboardManager::class.java)
                                ?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            clipboardText = clip
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Load Local", color = CyberCyan)
                    }
                    Button(
                        onClick = { if (clipboardText.isNotBlank()) onSendClipboard(clipboardText) },
                        enabled = isLive && clipboardText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Send to Phone")
                    }
                }
            }
        }
    }
}

private fun sectionIcon(section: PlatformSection): ImageVector = when (section) {
    PlatformSection.MANAGER -> Icons.Filled.Devices
    PlatformSection.PHONE_VIEW -> Icons.Filled.PhoneAndroid
    PlatformSection.TOOLS -> Icons.Filled.Build
    PlatformSection.SETTINGS -> Icons.Filled.Settings
}
