package com.example.local.ui

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Square
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.local.LocalNavDestination
import com.example.local.SnLocalUiState
import com.example.local.data.LocalDeviceProfileEntity
import com.example.local.data.ProfileShortcutEntity
import com.example.local.system.LocalAppItem
import com.example.local.system.LocalRootState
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SnRealisticPhoneScreen(
    state: SnLocalUiState,
    activeProfile: LocalDeviceProfileEntity?,
    shortcuts: List<ProfileShortcutEntity>,
    onLaunchApp: (LocalAppItem) -> Unit,
    onLaunchPackage: (String, String) -> Unit,
    onOpenSystemSetting: (String, String) -> Unit,
    onAddShortcut: (LocalAppItem, Int, String?) -> Unit,
    onRemoveShortcut: (Long) -> Unit,
    onToggleTorch: () -> Unit,
    onNavigate: (LocalNavDestination) -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    var clockTime by remember { mutableStateOf(nowFormatted("HH:mm")) }
    var clockDate by remember { mutableStateOf(nowFormatted("EEE, d MMMM")) }
    var showShade by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }
    var openFolderName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            clockTime = nowFormatted("HH:mm")
            clockDate = nowFormatted("EEE, d MMMM")
            delay(15_000L)
        }
    }

    val snap = state.telemetry
    val batteryPct = snap?.battery?.percent ?: 0
    val netLabel = snap?.network?.transportLabel ?: "Offline"
    val appByPkg = remember(state.installedApps) { state.installedApps.associateBy { it.packageName } }
    val cols = (activeProfile?.gridColumns ?: 4).coerceIn(4, 5)
    val profileWallpaper = activeProfile?.wallpaperKey ?: "cobalt_glass"

    val page0Folders = remember(shortcuts) {
        shortcuts.filter { it.pageIndex == 0 && !it.folderName.isNullOrBlank() }
            .groupBy { it.folderName!! }
    }
    val page0Direct = remember(shortcuts) {
        shortcuts.filter { it.pageIndex == 0 && it.folderName.isNullOrBlank() }
    }
    val page1Shortcuts = remember(shortcuts) {
        shortcuts.filter { it.pageIndex == 1 }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper Background
        ProfileWallpaperBackground(
            wallpaperKey = profileWallpaper,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle dark scrim for crisp text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.58f)
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Realistic Android Status Bar (tap or swipe down for Quick Settings & Notifications)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.30f))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount > 14f) showShade = true
                        }
                    }
                    .clickable { showShade = !showShade }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("phone_status_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(clockTime, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = CyberCyan, modifier = Modifier.size(14.dp))
                    Text(
                        text = "HOST ANDROID ${snap?.specs?.androidVersion ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.Wifi, contentDescription = netLabel, tint = Color.White, modifier = Modifier.size(14.dp))
                    Icon(Icons.Filled.SignalCellularAlt, contentDescription = "Signal", tint = Color.White, modifier = Modifier.size(14.dp))
                    Icon(Icons.Filled.BatteryChargingFull, contentDescription = "Battery", tint = EmeraldMint, modifier = Modifier.size(16.dp))
                    Text("$batteryPct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                }
            }

            // Subtle Profile Indicator Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable { onNavigate(LocalNavDestination.PROFILES) }
                ) {
                    Text(
                        text = activeProfile?.name ?: "Primary Profile",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CyberCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clickable { showShade = true }
                        .testTag("open_quick_settings_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Shade", tint = Color.White, modifier = Modifier.size(14.dp))
                        Text("Quick Settings", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            // Multi-Page Android Home Screen
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Clock & Date Widget
                        if (activeProfile?.showClockWidget != false) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = clockTime,
                                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
                                    color = Color.White
                                )
                                Text(
                                    text = clockDate,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CyberCyan
                                )
                            }
                        }

                        // Real Live Hardware Widget
                        if (activeProfile?.showSystemWidget != false && snap != null) {
                            Surface(
                                color = ObsidianSurface.copy(alpha = 0.68f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, ObsidianCardBorder.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigate(LocalNavDestination.DEVICE_INFO) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MiniWidgetStat(Icons.Filled.Memory, "RAM", "${snap.ram.usedPercent}%", CyberCyan)
                                    MiniWidgetStat(Icons.Filled.Storage, "Free", formatLocalBytes(snap.storage.availableBytes), EmeraldMint)
                                    MiniWidgetStat(Icons.Filled.DeveloperBoard, "CPU", "${snap.cpu.coreCount} Cores", ElectricBlueBright)
                                    MiniWidgetStat(Icons.Filled.BatteryChargingFull, "Batt", "${snap.battery.percent}%", RealmeAmber)
                                }
                            }
                        }

                        // Search Pill (opens App Drawer)
                        Surface(
                            color = ObsidianSurface.copy(alpha = 0.62f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDrawer = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Search apps", tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Text("Search installed apps & tools...", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            }
                        }

                        // Folders + App Shortcuts Grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cols),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Built-in Local Tools Folder
                            item(key = "folder_sn_tools") {
                                HomeFolderTile(
                                    name = "SN Tools",
                                    accent = ElectricBlueBright,
                                    count = 4,
                                    onClick = { openFolderName = "__SN_TOOLS__" }
                                )
                            }
                            // User-created Folders
                            items(page0Folders.keys.toList(), key = { "folder_$it" }) { fName ->
                                HomeFolderTile(
                                    name = fName,
                                    accent = CyberCyan,
                                    count = page0Folders[fName]?.size ?: 0,
                                    onClick = { openFolderName = fName }
                                )
                            }
                            // User-pinned App Shortcuts on Page 1
                            items(page0Direct, key = { "sc_${it.id}" }) { sc ->
                                val app = appByPkg[sc.packageName]
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (app != null) onLaunchApp(app) else onLaunchPackage(sc.packageName, sc.label)
                                        }
                                        .padding(4.dp)
                                ) {
                                    AppDrawableIcon(drawable = app?.icon, fallbackLabel = sc.label, size = 50.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = sc.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            // Add shortcut button
                            item(key = "add_app_shortcut") {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { showDrawer = true }
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ObsidianSurface.copy(alpha = 0.72f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add app", tint = CyberCyan, modifier = Modifier.size(26.dp))
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text("Add App", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
                                }
                            }
                        }
                    }
                } else {
                    // Page 2: System Controls & Secondary Shortcuts
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Workspace & System",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cols),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            item { BuiltInTile("App Manager", Icons.Filled.Apps, ElectricBlueBright) { onNavigate(LocalNavDestination.APPS) } }
                            item { BuiltInTile("Files (SAF)", Icons.Filled.Folder, RealmeAmber) { onNavigate(LocalNavDestination.FILES) } }
                            item { BuiltInTile("Root Check", Icons.Filled.AdminPanelSettings, ErrorRed) { onNavigate(LocalNavDestination.ROOT) } }
                            item { BuiltInTile("Hardware", Icons.Filled.DeveloperBoard, CyberCyan) { onNavigate(LocalNavDestination.DEVICE_INFO) } }
                            item { BuiltInTile("Profiles", Icons.Filled.Tune, EmeraldMint) { onNavigate(LocalNavDestination.PROFILES) } }
                            item { BuiltInTile("Settings", Icons.Filled.Settings, Color(0xFF93C5FD)) { onNavigate(LocalNavDestination.SETTINGS) } }
                            items(page1Shortcuts, key = { "p1_${it.id}" }) { sc ->
                                val app = appByPkg[sc.packageName]
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (app != null) onLaunchApp(app) else onLaunchPackage(sc.packageName, sc.label)
                                        }
                                        .padding(4.dp)
                                ) {
                                    AppDrawableIcon(drawable = app?.icon, fallbackLabel = sc.label, size = 50.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(sc.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // Page Indicator Dots + App Drawer Handle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDrawer = true }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { idx ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) CyberCyan else Color.White.copy(alpha = 0.4f))
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text("Apps Drawer", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            }

            // Bottom Smartphone Dock
            if (activeProfile?.showDock != false) {
                Surface(
                    color = Color.Black.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockIcon("Phone", Icons.Filled.Phone, EmeraldMint) {
                            onOpenSystemSetting(android.content.Intent.ACTION_DIAL, "Phone")
                        }
                        DockIcon("Apps", Icons.Filled.Apps, ElectricBlueBright) { showDrawer = true }
                        DockIcon("Files", Icons.Filled.Folder, RealmeAmber) { onNavigate(LocalNavDestination.FILES) }
                        DockIcon("Browser", Icons.Filled.Language, CyberCyan) {
                            onLaunchPackage("com.android.chrome", "Browser")
                        }
                        DockIcon("Settings", Icons.Filled.Settings, Color(0xFF93C5FD)) {
                            onOpenSystemSetting(Settings.ACTION_SETTINGS, "Android Settings")
                        }
                    }
                }
            }

            // Realistic Android 3-Button Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    when {
                        openFolderName != null -> openFolderName = null
                        showDrawer -> showDrawer = false
                        showShade -> showShade = false
                        pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
                        else -> onNavigate(LocalNavDestination.PROFILES)
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                }
                IconButton(onClick = {
                    openFolderName = null
                    showDrawer = false
                    showShade = false
                    scope.launch { pagerState.animateScrollToPage(0) }
                }) {
                    Icon(Icons.Filled.Circle, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { onNavigate(LocalNavDestination.PROFILES) }) {
                    Icon(Icons.Filled.Square, contentDescription = "Profiles Switcher", tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
        }

        // Expandable Notification Panel & Quick Settings Shade
        AnimatedVisibility(
            visible = showShade,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            QuickSettingsShadeOverlay(
                clockTime = clockTime,
                clockDate = clockDate,
                state = state,
                torchEnabled = state.torchEnabled,
                onToggleTorch = onToggleTorch,
                onOpenSetting = { action, title ->
                    showShade = false
                    onOpenSystemSetting(action, title)
                },
                onOpenRoot = {
                    showShade = false
                    onNavigate(LocalNavDestination.ROOT)
                },
                onOpenMonitor = {
                    showShade = false
                    onNavigate(LocalNavDestination.DEVICE_INFO)
                },
                onDismiss = { showShade = false }
            )
        }

        // Expandable App Drawer Overlay
        AnimatedVisibility(
            visible = showDrawer,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            AppDrawerOverlay(
                apps = state.installedApps,
                onLaunch = {
                    showDrawer = false
                    onLaunchApp(it)
                },
                onPin = { app ->
                    onAddShortcut(app, pagerState.currentPage, null)
                },
                onClose = { showDrawer = false }
            )
        }
    }

    // Folder Expansion Dialog
    openFolderName?.let { folderKey ->
        AlertDialog(
            onDismissRequest = { openFolderName = null },
            containerColor = ObsidianSurface,
            title = {
                Text(
                    text = if (folderKey == "__SN_TOOLS__") "SN Tools" else folderKey,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (folderKey == "__SN_TOOLS__") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderActionRow("App Manager & APK Installer", Icons.Filled.Apps, ElectricBlueBright) {
                            openFolderName = null; onNavigate(LocalNavDestination.APPS)
                        }
                        FolderActionRow("Local File Manager (SAF)", Icons.Filled.Folder, RealmeAmber) {
                            openFolderName = null; onNavigate(LocalNavDestination.FILES)
                        }
                        FolderActionRow("Root Verification Manager", Icons.Filled.AdminPanelSettings, ErrorRed) {
                            openFolderName = null; onNavigate(LocalNavDestination.ROOT)
                        }
                        FolderActionRow("Live Hardware Monitor", Icons.Filled.DeveloperBoard, CyberCyan) {
                            openFolderName = null; onNavigate(LocalNavDestination.DEVICE_INFO)
                        }
                    }
                } else {
                    val itemsInFolder = page0Folders[folderKey].orEmpty()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsInFolder.forEach { sc ->
                            val app = appByPkg[sc.packageName]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        openFolderName = null
                                        if (app != null) onLaunchApp(app) else onLaunchPackage(sc.packageName, sc.label)
                                    }
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppDrawableIcon(drawable = app?.icon, fallbackLabel = sc.label, size = 38.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(sc.label, color = Color.White, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onRemoveShortcut(sc.id) }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { openFolderName = null }) { Text("Close", color = CyberCyan) }
            }
        )
    }
}

@Composable
private fun QuickSettingsShadeOverlay(
    clockTime: String,
    clockDate: String,
    state: SnLocalUiState,
    torchEnabled: Boolean,
    onToggleTorch: () -> Unit,
    onOpenSetting: (String, String) -> Unit,
    onOpenRoot: () -> Unit,
    onOpenMonitor: () -> Unit,
    onDismiss: () -> Unit
) {
    val snap = state.telemetry
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.96f))
            .clickable(onClick = onDismiss)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(clockTime, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text(clockDate, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close shade", tint = Color.White)
                }
            }

            // Real Quick Settings Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Wi-Fi", snap?.network?.transportLabel ?: "Settings", Icons.Filled.Wifi, snap?.network?.isConnected == true, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_WIFI_SETTINGS, "Wi-Fi")
                    }
                    QsTile("Bluetooth", "System", Icons.Filled.Bluetooth, false, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Torch", if (torchEnabled) "ON" else "OFF", if (torchEnabled) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff, torchEnabled, Modifier.weight(1f)) {
                        onToggleTorch()
                    }
                    QsTile("Display", "Brightness", Icons.Filled.Brightness6, false, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_DISPLAY_SETTINGS, "Display")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Sound", "Volume", Icons.Filled.VolumeUp, false, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_SOUND_SETTINGS, "Sound")
                    }
                    QsTile("Airplane", "Network", Icons.Filled.AirplanemodeActive, false, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_AIRPLANE_MODE_SETTINGS, "Airplane Mode")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Battery", "${snap?.battery?.percent ?: 0}%", Icons.Filled.BatterySaver, snap?.battery?.isCharging == true, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_BATTERY_SAVER_SETTINGS, "Battery")
                    }
                    QsTile("Settings", "System", Icons.Filled.Settings, false, Modifier.weight(1f)) {
                        onOpenSetting(Settings.ACTION_SETTINGS, "Android Settings")
                    }
                }
            }

            // Live Honest Notification Cards
            Text("Device Status Notifications", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            NotificationCard(
                title = "Host Hardware Live",
                body = snap?.let {
                    "${it.specs.model} • Android ${it.specs.androidVersion} • RAM ${it.ram.availableMb} MB free • ${"%.1f".format(it.battery.temperatureC)} °C"
                } ?: "Reading hardware metrics...",
                accent = CyberCyan,
                onClick = onOpenMonitor
            )
            NotificationCard(
                title = "Root Security Check",
                body = state.rootReport?.rootState?.label ?: "Not checked yet",
                accent = if (state.rootReport?.rootState == LocalRootState.ROOT_ACTIVE) EmeraldMint else RealmeAmber,
                onClick = onOpenRoot
            )
        }
    }
}

@Composable
private fun QsTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (active) ElectricBlue else ObsidianSurfaceVariant,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (active) CyberCyan.copy(alpha = 0.7f) else ObsidianCardBorder),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
            }
        }
    }
}

@Composable
private fun NotificationCard(title: String, body: String, accent: Color, onClick: () -> Unit) {
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(body, style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
    }
}

@Composable
private fun AppDrawerOverlay(
    apps: List<LocalAppItem>,
    onLaunch: (LocalAppItem) -> Unit,
    onPin: (LocalAppItem) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        apps.filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.96f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search installed apps (${apps.size})") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = ObsidianCardBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Close drawer", tint = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onLaunch(app) }
                        .padding(4.dp)
                ) {
                    AppDrawableIcon(drawable = app.icon, fallbackLabel = app.label, size = 48.dp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "+ Home",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        modifier = Modifier
                            .clickable { onPin(app) }
                            .padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniWidgetStat(icon: ImageVector, label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun HomeFolderTile(name: String, accent: Color, count: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accent.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Folder, contentDescription = name, tint = accent, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text("$name ($count)", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BuiltInTile(label: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DockIcon(label: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun FolderActionRow(title: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            Text(title, color = Color.White, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun nowFormatted(pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
