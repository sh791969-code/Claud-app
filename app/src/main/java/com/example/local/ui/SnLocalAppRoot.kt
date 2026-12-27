package com.example.local.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.local.LocalNavDestination
import com.example.local.SnLocalViewModel
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextSecondary

@Composable
fun SnLocalAppRoot(viewModel: SnLocalViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val logs by viewModel.activityLogs.collectAsStateWithLifecycle()
    val savedFolders by viewModel.savedFolders.collectAsStateWithLifecycle()
    val pinnedApps by viewModel.pinnedApps.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val allShortcuts by viewModel.allShortcuts.collectAsStateWithLifecycle()

    if (state.destination != LocalNavDestination.PHONE) {
        BackHandler {
            viewModel.navigate(LocalNavDestination.PHONE)
        }
    }

    val mobileTabs = listOf(
        LocalNavDestination.PHONE,
        LocalNavDestination.PROFILES,
        LocalNavDestination.APPS,
        LocalNavDestination.FILES,
        LocalNavDestination.DEVICE_INFO
    )

    val railTabs = listOf(
        LocalNavDestination.PHONE,
        LocalNavDestination.PROFILES,
        LocalNavDestination.APPS,
        LocalNavDestination.FILES,
        LocalNavDestination.DEVICE_INFO,
        LocalNavDestination.ROOT,
        LocalNavDestination.SETTINGS
    )

    val activeProfile = remember(profiles, state.activeProfileId) {
        profiles.firstOrNull { it.id == state.activeProfileId } ?: profiles.firstOrNull()
    }
    val activeShortcuts = remember(allShortcuts, activeProfile) {
        allShortcuts.filter { it.profileId == activeProfile?.id }
    }
    val shortcutCounts = remember(allShortcuts) {
        allShortcuts.groupingBy { it.profileId }.eachCount()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(containerColor = ObsidianSurface, modifier = Modifier.fillMaxHeight()) {
                    railTabs.forEach { dest ->
                        NavigationRailItem(
                            selected = state.destination == dest,
                            onClick = { viewModel.navigate(dest) },
                            icon = { Icon(destIcon(dest), contentDescription = dest.label) },
                            label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                    LocalFeedbackBanner(state.bannerMessage, state.bannerIsError, viewModel::clearBanner)
                    DestinationContent(
                        viewModel = viewModel,
                        state = state,
                        prefs = prefs,
                        logs = logs,
                        savedFolders = savedFolders,
                        pinnedApps = pinnedApps,
                        profiles = profiles,
                        activeProfile = activeProfile,
                        activeShortcuts = activeShortcuts,
                        shortcutCounts = shortcutCounts,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = ObsidianSurface) {
                        mobileTabs.forEach { dest ->
                            NavigationBarItem(
                                selected = state.destination == dest,
                                onClick = { viewModel.navigate(dest) },
                                icon = { Icon(destIcon(dest), contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlueBright,
                                    selectedTextColor = ElectricBlueBright,
                                    indicatorColor = ObsidianSurfaceVariant,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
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
                    LocalFeedbackBanner(state.bannerMessage, state.bannerIsError, viewModel::clearBanner)
                    DestinationContent(
                        viewModel = viewModel,
                        state = state,
                        prefs = prefs,
                        logs = logs,
                        savedFolders = savedFolders,
                        pinnedApps = pinnedApps,
                        profiles = profiles,
                        activeProfile = activeProfile,
                        activeShortcuts = activeShortcuts,
                        shortcutCounts = shortcutCounts,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DestinationContent(
    viewModel: SnLocalViewModel,
    state: com.example.local.SnLocalUiState,
    prefs: com.example.local.data.SnLocalPreferences,
    logs: List<com.example.local.data.LocalActivityLogEntity>,
    savedFolders: List<com.example.local.data.SavedSafFolderEntity>,
    pinnedApps: List<com.example.local.data.PinnedLocalAppEntity>,
    profiles: List<com.example.local.data.LocalDeviceProfileEntity>,
    activeProfile: com.example.local.data.LocalDeviceProfileEntity?,
    activeShortcuts: List<com.example.local.data.ProfileShortcutEntity>,
    shortcutCounts: Map<Long, Int>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(targetState = state.destination, label = "sn_local_nav") { dest ->
            when (dest) {
                LocalNavDestination.PHONE -> SnRealisticPhoneScreen(
                    state = state,
                    activeProfile = activeProfile,
                    profileStorageBytes = activeProfile?.let { state.profileStorageSizes[it.id] } ?: 0L,
                    shortcuts = activeShortcuts,
                    onUpdateProfile = viewModel::updateProfile,
                    onClearProfileFiles = viewModel::clearProfileSandboxFiles,
                    onStorageChanged = viewModel::refreshProfileStorageSizes,
                    onAddShortcut = viewModel::addShortcutToActiveProfile,
                    onRemoveShortcut = viewModel::removeShortcut,
                    onToggleTorch = viewModel::toggleTorch,
                    onRefreshMonitor = {
                        viewModel.refreshTelemetry()
                        viewModel.refreshVirtualizationReport()
                    },
                    onPassiveRootRefresh = viewModel::inspectRootPassively,
                    onVerifyRoot = viewModel::verifyRootExplicitly,
                    onNavigate = viewModel::navigate
                )
                LocalNavDestination.PROFILES -> SnLocalProfilesScreen(
                    profiles = profiles,
                    activeProfileId = activeProfile?.id,
                    storageSizes = state.profileStorageSizes,
                    shortcutCounts = shortcutCounts,
                    virtReport = state.virtualizationReport,
                    glowEnabled = prefs.blueGlowEnabled,
                    onRefreshVirt = viewModel::refreshVirtualizationReport,
                    onSelectAndOpen = { id -> viewModel.selectProfile(id, openPhone = true) },
                    onCreateProfile = viewModel::createProfile,
                    onUpdateProfile = viewModel::updateProfile,
                    onDeleteProfile = viewModel::deleteProfile
                )
                LocalNavDestination.DASHBOARD -> SnLocalDashboardScreen(
                    state = state,
                    prefs = prefs,
                    onRefresh = viewModel::refreshTelemetry,
                    onNavigate = viewModel::navigate
                )
                LocalNavDestination.DEVICE_INFO -> SnLocalDeviceInfoScreen(
                    state = state,
                    glowEnabled = prefs.blueGlowEnabled,
                    onRefresh = {
                        viewModel.refreshTelemetry()
                        viewModel.refreshVirtualizationReport()
                    }
                )
                LocalNavDestination.APPS -> SnLocalAppManagerScreen(
                    state = state,
                    showSystemApps = prefs.showSystemApps,
                    pinnedApps = pinnedApps,
                    onToggleSystemApps = viewModel::setShowSystemApps,
                    onRefresh = { viewModel.refreshInstalledApps(prefs.showSystemApps) },
                    onLaunch = viewModel::launchLocalApp,
                    onOpenPermissions = viewModel::openAppPermissions,
                    onTogglePin = viewModel::togglePinApp,
                    onAddToProfile = viewModel::addShortcutToActiveProfile,
                    onUninstall = viewModel::requestUninstall,
                    onInstallApk = { uri -> viewModel.installApkFromUri(uri) }
                )
                LocalNavDestination.FILES -> SnLocalFileManagerScreen(
                    state = state,
                    savedFolders = savedFolders,
                    glowEnabled = prefs.blueGlowEnabled,
                    onFolderPicked = viewModel::onFolderPicked,
                    onOpenSavedFolder = { f -> viewModel.openSavedTree(Uri.parse(f.uriString), f.displayName) },
                    onRemoveSavedFolder = viewModel::removeSavedFolder,
                    onOpenSubfolder = viewModel::openSafFolder,
                    onNavigateUp = viewModel::navigateSafUp,
                    onRefresh = viewModel::refreshCurrentSafFolder,
                    onCreateFolder = viewModel::createSafFolder,
                    onStageClipboard = viewModel::stageFileClipboard,
                    onClearClipboard = viewModel::clearFileClipboard,
                    onPasteHere = viewModel::pasteClipboardHere,
                    onRenameEntry = viewModel::renameSafEntry,
                    onDeleteEntry = viewModel::deleteSafEntry,
                    onShareFile = viewModel::shareSafFile,
                    onOpenFile = viewModel::openSafFile,
                    onInstallApkPicker = { uri -> viewModel.installApkFromUri(uri) }
                )
                LocalNavDestination.ROOT -> SnLocalRootScreen(
                    state = state,
                    glowEnabled = prefs.blueGlowEnabled,
                    onPassiveRefresh = viewModel::inspectRootPassively,
                    onVerifyRoot = viewModel::verifyRootExplicitly
                )
                LocalNavDestination.SETTINGS -> SnLocalSettingsScreen(
                    prefs = prefs,
                    logs = logs,
                    onSaveLabel = viewModel::updateDeviceLabel,
                    onSetCompact = viewModel::setCompactDashboard,
                    onSetGlow = viewModel::setBlueGlowEnabled,
                    onSetAutoRefresh = viewModel::setAutoRefreshMetrics,
                    onSetShowSystemApps = viewModel::setShowSystemApps,
                    onOpenSystemSetting = viewModel::openSystemSetting,
                    onClearLogs = viewModel::clearActivityLogs
                )
            }
        }
    }
}

private fun destIcon(dest: LocalNavDestination): ImageVector = when (dest) {
    LocalNavDestination.PHONE -> Icons.Filled.PhoneAndroid
    LocalNavDestination.PROFILES -> Icons.Filled.Layers
    LocalNavDestination.APPS -> Icons.Filled.Apps
    LocalNavDestination.FILES -> Icons.Filled.Folder
    LocalNavDestination.DEVICE_INFO -> Icons.Filled.DeveloperBoard
    LocalNavDestination.ROOT -> Icons.Filled.AdminPanelSettings
    LocalNavDestination.SETTINGS -> Icons.Filled.Settings
    LocalNavDestination.DASHBOARD -> Icons.Filled.Dashboard
}
