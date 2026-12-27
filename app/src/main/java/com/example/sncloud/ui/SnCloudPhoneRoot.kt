package com.example.sncloud.ui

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
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MonitorHeart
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sncloud.SnCloudViewModel
import com.example.sncloud.SnNavTab
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextSecondary

@Composable
fun SnCloudPhoneRoot(viewModel: SnCloudViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (!state.isAuthenticated) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            SnLoginScreen(
                state = state,
                onServerUrlChange = viewModel::updateServerUrl,
                onLogin = viewModel::login,
                onDismissBanner = viewModel::clearBanner
            )
        }
        return
    }

    if (state.activeTab != SnNavTab.DASHBOARD) {
        BackHandler {
            if (state.isRemoteFullscreen) {
                viewModel.setRemoteFullscreen(false)
            } else {
                viewModel.setTab(SnNavTab.DASHBOARD)
            }
        }
    }

    val mobileTabs = listOf(
        SnNavTab.DASHBOARD,
        SnNavTab.PHONE,
        SnNavTab.ROOT,
        SnNavTab.FILES,
        SnNavTab.APPS
    )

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
                if (!state.isRemoteFullscreen) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        SnNavTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.setTab(tab) },
                                icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    SnActionProgressBar(state.actionInProgress)
                    SnFeedbackBanner(
                        message = state.bannerMessage,
                        isError = state.bannerIsError,
                        errorCode = state.lastErrorCode,
                        onDismiss = viewModel::clearBanner
                    )
                    SnTabContent(state = state, viewModel = viewModel, modifier = Modifier.weight(1f))
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!state.isRemoteFullscreen) {
                        NavigationBar(containerColor = ObsidianSurface) {
                            mobileTabs.forEach { tab ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.setTab(tab) },
                                    icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    SnActionProgressBar(state.actionInProgress)
                    SnFeedbackBanner(
                        message = state.bannerMessage,
                        isError = state.bannerIsError,
                        errorCode = state.lastErrorCode,
                        onDismiss = viewModel::clearBanner
                    )
                    SnTabContent(state = state, viewModel = viewModel, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SnTabContent(
    state: com.example.sncloud.SnUiState,
    viewModel: SnCloudViewModel,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(targetState = state.activeTab, label = "sn_tab_transition") { tab ->
            when (tab) {
                SnNavTab.DASHBOARD -> SnDashboardScreen(
                    state = state,
                    onRefresh = viewModel::refreshDashboard,
                    onStartPhone = viewModel::startPhone,
                    onStopPhone = viewModel::stopPhone,
                    onRestartPhone = viewModel::restartPhone,
                    onOpenPhone = { viewModel.setTab(SnNavTab.PHONE) },
                    onOpenSettings = { viewModel.setTab(SnNavTab.SETTINGS) },
                    onOpenRoot = { viewModel.setTab(SnNavTab.ROOT) },
                    onOpenMonitor = { viewModel.setTab(SnNavTab.MONITOR) }
                )
                SnNavTab.PHONE -> SnRemoteViewerScreen(
                    state = state,
                    onStartStream = viewModel::startStreamSession,
                    onRefreshStream = viewModel::refreshStreamStatus,
                    onSendInput = viewModel::sendRemoteInput,
                    onRotate = viewModel::rotatePhone,
                    onScreenshot = viewModel::takeScreenshot,
                    onToggleFullscreen = viewModel::setRemoteFullscreen
                )
                SnNavTab.ROOT -> SnRootManagerScreen(
                    state = state,
                    onRefresh = viewModel::refreshRoot,
                    onVerifyRoot = viewModel::verifyRoot,
                    onTogglePermission = viewModel::setRootPermission
                )
                SnNavTab.FILES -> SnFilesScreen(
                    state = state,
                    onListDir = viewModel::listFiles,
                    onUploadUri = { uri, install -> viewModel.uploadUri(uri, autoInstallApk = install) },
                    onDownloadFile = { entry -> viewModel.downloadFileToCache(entry.path, entry.name) },
                    onCreateFolder = viewModel::createFolder,
                    onRenameFile = viewModel::renameFile,
                    onDeleteFile = viewModel::deleteFile,
                    onInstallApk = viewModel::installApk
                )
                SnNavTab.APPS -> SnAppsScreen(
                    state = state,
                    onRefresh = viewModel::refreshApps,
                    onUploadAndInstallApk = { uri -> viewModel.uploadUri(uri, targetDir = "/sdcard/Download", autoInstallApk = true) },
                    onLaunch = viewModel::launchApp,
                    onForceStop = viewModel::forceStopApp,
                    onClearData = viewModel::clearAppData,
                    onUninstall = viewModel::uninstallApp
                )
                SnNavTab.MONITOR -> SnMonitoringScreen(
                    state = state,
                    onRefresh = viewModel::refreshMetrics,
                    onToggleAutoRefresh = viewModel::toggleAutoRefreshMetrics
                )
                SnNavTab.SETTINGS -> SnDeviceSettingsScreen(
                    state = state,
                    onSave = viewModel::saveDeviceSettings,
                    onRestart = viewModel::restartPhone,
                    onShutdown = viewModel::stopPhone,
                    onLogout = viewModel::logout
                )
            }
        }
    }
}

private fun tabIcon(tab: SnNavTab): ImageVector = when (tab) {
    SnNavTab.DASHBOARD -> Icons.Filled.Dashboard
    SnNavTab.PHONE -> Icons.Filled.PhoneAndroid
    SnNavTab.ROOT -> Icons.Filled.AdminPanelSettings
    SnNavTab.FILES -> Icons.Filled.Folder
    SnNavTab.APPS -> Icons.Filled.Apps
    SnNavTab.MONITOR -> Icons.Filled.MonitorHeart
    SnNavTab.SETTINGS -> Icons.Filled.Settings
}
