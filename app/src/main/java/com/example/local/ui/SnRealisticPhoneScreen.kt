package com.example.local.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Square
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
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
import com.example.local.system.CloudAppLaunchOutcome
import com.example.local.system.CloudPhoneIsolationPolicy
import com.example.local.system.InternalCloudApp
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

/**
 * Strictly isolated Cloud Phone UI.
 * ZERO host-app redirections, ZERO Intent.ACTION_DIAL, ZERO Settings.ACTION_* launches.
 * Every built-in app opens internally; every unsupported external app displays a clear "Not Supported" modal.
 */
@Composable
fun SnRealisticPhoneScreen(
    state: SnLocalUiState,
    activeProfile: LocalDeviceProfileEntity?,
    profileStorageBytes: Long,
    shortcuts: List<ProfileShortcutEntity>,
    onUpdateProfile: (LocalDeviceProfileEntity) -> Unit,
    onClearProfileFiles: (LocalDeviceProfileEntity) -> Unit,
    onStorageChanged: () -> Unit,
    onAddShortcut: (LocalAppItem, Int, String?) -> Unit,
    onRemoveShortcut: (Long) -> Unit,
    onToggleTorch: () -> Unit,
    onRefreshMonitor: () -> Unit,
    onPassiveRootRefresh: () -> Unit,
    onVerifyRoot: () -> Unit,
    onNavigate: (LocalNavDestination) -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    var clockTime by remember { mutableStateOf(nowFormatted("HH:mm")) }
    var clockDate by remember { mutableStateOf(nowFormatted("EEE, d MMMM")) }
    var showShade by remember { mutableStateOf(false) }
    var showDrawer by remember { mutableStateOf(false) }
    var openFolderName by remember { mutableStateOf<String?>(null) }
    var activeInternalApp by remember { mutableStateOf<InternalCloudApp?>(null) }
    var blockedOutcome by remember { mutableStateOf<Pair<CloudAppLaunchOutcome.NotSupported, Long?>?>(null) }
    var shadeNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            clockTime = nowFormatted("HH:mm")
            clockDate = nowFormatted("EEE, d MMMM")
            delay(15_000L)
        }
    }

    val safeProfile = activeProfile ?: LocalDeviceProfileEntity(
        id = 0L,
        name = "Primary Profile",
        storageFolderName = "profile_default",
        isDefault = true
    )

    val handleCloudLaunch: (String, String, Long?) -> Unit = { pkg, label, shortcutId ->
        when (val outcome = CloudPhoneIsolationPolicy.resolveLaunch(pkg, label)) {
            is CloudAppLaunchOutcome.OpenInternal -> {
                showDrawer = false
                showShade = false
                openFolderName = null
                if (outcome.app == InternalCloudApp.PROFILES) {
                    onNavigate(LocalNavDestination.PROFILES)
                } else {
                    activeInternalApp = outcome.app
                }
            }
            is CloudAppLaunchOutcome.NotSupported -> {
                showDrawer = false
                openFolderName = null
                blockedOutcome = outcome to shortcutId
            }
        }
    }

    // Layered BackHandler keeps navigation strictly inside Cloud Phone
    BackHandler(
        enabled = blockedOutcome != null || openFolderName != null || showDrawer || activeInternalApp != null || showShade || pagerState.currentPage != 0
    ) {
        when {
            blockedOutcome != null -> blockedOutcome = null
            openFolderName != null -> openFolderName = null
            showDrawer -> showDrawer = false
            activeInternalApp != null -> activeInternalApp = null
            showShade -> showShade = false
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    val snap = state.telemetry
    val batteryPct = snap?.battery?.percent ?: 0
    val netLabel = snap?.network?.transportLabel ?: "Offline"
    val appByPkg = remember(state.installedApps) { state.installedApps.associateBy { it.packageName } }
    val cols = CloudPhoneIsolationPolicy.clampGridColumns(safeProfile.gridColumns)
    val dimAlpha = ((100 - CloudPhoneIsolationPolicy.clampBrightness(safeProfile.brightnessPercent)) / 100f) * 0.65f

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
            wallpaperKey = safeProfile.wallpaperKey,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.36f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.58f)
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Realistic Status Bar (always opens INTERNAL Quick Settings Shade)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.32f))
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
                    if (safeProfile.notificationsEnabled) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = CyberCyan, modifier = Modifier.size(14.dp))
                    }
                    Icon(Icons.Filled.Shield, contentDescription = "Isolated", tint = EmeraldMint, modifier = Modifier.size(13.dp))
                    Text(
                        text = "ISOLATED • ${safeProfile.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(
                        if (safeProfile.profileAirplaneTag) Icons.Filled.AirplanemodeActive else Icons.Filled.Wifi,
                        contentDescription = netLabel,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Icon(Icons.Filled.SignalCellularAlt, contentDescription = "Signal", tint = Color.White, modifier = Modifier.size(14.dp))
                    Icon(
                        if (safeProfile.batterySaverMode) Icons.Filled.BatterySaver else Icons.Filled.BatteryChargingFull,
                        contentDescription = "Battery",
                        tint = if (safeProfile.batterySaverMode) RealmeAmber else EmeraldMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("$batteryPct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                }
            }

            // Active Internal App View (Settings, Files, Notes, Calculator, Monitor, Root Check)
            val currentInternal = activeInternalApp
            if (currentInternal != null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (currentInternal) {
                        InternalCloudApp.SETTINGS -> InternalCloudSettingsScreen(
                            profile = safeProfile,
                            storageBytes = profileStorageBytes,
                            onUpdateProfile = onUpdateProfile,
                            onClearProfileFiles = { onClearProfileFiles(safeProfile) },
                            onBack = { activeInternalApp = null }
                        )
                        InternalCloudApp.FILES -> InternalProfileFilesScreen(
                            profile = safeProfile,
                            onStorageChanged = onStorageChanged,
                            onBack = { activeInternalApp = null }
                        )
                        InternalCloudApp.NOTES -> InternalNotesAppScreen(
                            profile = safeProfile,
                            onSaveNotes = { txt -> onUpdateProfile(safeProfile.copy(profileNotes = txt)) },
                            onBack = { activeInternalApp = null }
                        )
                        InternalCloudApp.CALCULATOR -> InternalCalculatorAppScreen(
                            profileName = safeProfile.name,
                            onBack = { activeInternalApp = null }
                        )
                        InternalCloudApp.DEVICE_INFO -> Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
                            SnLocalDeviceInfoScreen(
                                state = state,
                                glowEnabled = true,
                                onRefresh = onRefreshMonitor
                            )
                        }
                        InternalCloudApp.ROOT_CHECK -> Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
                            SnLocalRootScreen(
                                state = state,
                                glowEnabled = true,
                                onPassiveRefresh = onPassiveRootRefresh,
                                onVerifyRoot = onVerifyRoot
                            )
                        }
                        InternalCloudApp.PROFILES -> Unit
                    }
                }
            } else {
                // Profile Indicator + Quick Settings Button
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
                        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.45f)),
                        modifier = Modifier.clickable { onNavigate(LocalNavDestination.PROFILES) }
                    ) {
                        Text(
                            text = "HOST ANDROID ${snap?.specs?.androidVersion ?: ""} • ${safeProfile.name}",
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

                // Multi-Page Home Screen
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
                            if (safeProfile.showClockWidget) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(clockTime, style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light), color = Color.White)
                                    Text(clockDate, style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                                }
                            }

                            if (safeProfile.showSystemWidget && snap != null) {
                                Surface(
                                    color = ObsidianSurface.copy(alpha = 0.70f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, ObsidianCardBorder.copy(alpha = 0.85f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { handleCloudLaunch(InternalCloudApp.DEVICE_INFO.packageId, "Monitor", null) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MiniWidgetStat(Icons.Filled.Memory, "RAM", "${snap.ram.usedPercent}%", CyberCyan)
                                        MiniWidgetStat(Icons.Filled.Storage, "Profile", formatLocalBytes(profileStorageBytes), EmeraldMint)
                                        MiniWidgetStat(Icons.Filled.DeveloperBoard, "CPU", "${snap.cpu.coreCount} Cores", ElectricBlueBright)
                                        MiniWidgetStat(Icons.Filled.BatteryChargingFull, "Batt", "${snap.battery.percent}%", RealmeAmber)
                                    }
                                }
                            }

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
                                    Text("Search Cloud Phone apps...", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.82f))
                                }
                            }

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                item(key = "builtin_settings") {
                                    BuiltInTile("Settings", Icons.Filled.Settings, ElectricBlueBright, tag = "home_icon_settings") {
                                        handleCloudLaunch(InternalCloudApp.SETTINGS.packageId, "Settings", null)
                                    }
                                }
                                item(key = "builtin_files") {
                                    BuiltInTile("Files", Icons.Filled.Folder, RealmeAmber, tag = "home_icon_files") {
                                        handleCloudLaunch(InternalCloudApp.FILES.packageId, "Files", null)
                                    }
                                }
                                item(key = "builtin_notes") {
                                    BuiltInTile("Notes", Icons.Filled.Description, CyberCyan, tag = "home_icon_notes") {
                                        handleCloudLaunch(InternalCloudApp.NOTES.packageId, "Notes", null)
                                    }
                                }
                                item(key = "builtin_calc") {
                                    BuiltInTile("Calculator", Icons.Filled.Calculate, EmeraldMint, tag = "home_icon_calc") {
                                        handleCloudLaunch(InternalCloudApp.CALCULATOR.packageId, "Calculator", null)
                                    }
                                }
                                item(key = "folder_sn_tools") {
                                    HomeFolderTile("Tools", ElectricBlueBright, 4) { openFolderName = "__SN_TOOLS__" }
                                }
                                items(page0Folders.keys.toList(), key = { "folder_$it" }) { fName ->
                                    HomeFolderTile(fName, CyberCyan, page0Folders[fName]?.size ?: 0) {
                                        openFolderName = fName
                                    }
                                }
                                items(page0Direct, key = { "sc_${it.id}" }) { sc ->
                                    val app = appByPkg[sc.packageName]
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { handleCloudLaunch(sc.packageName, sc.label, sc.id) }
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
                                            Icon(Icons.Filled.Add, contentDescription = "Open drawer", tint = CyberCyan, modifier = Modifier.size(26.dp))
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text("All Apps", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "${safeProfile.name} • Utilities",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                item { BuiltInTile("Settings", Icons.Filled.Settings, ElectricBlueBright) { handleCloudLaunch(InternalCloudApp.SETTINGS.packageId, "Settings", null) } }
                                item { BuiltInTile("Files", Icons.Filled.Folder, RealmeAmber) { handleCloudLaunch(InternalCloudApp.FILES.packageId, "Files", null) } }
                                item { BuiltInTile("Notes", Icons.Filled.Description, CyberCyan) { handleCloudLaunch(InternalCloudApp.NOTES.packageId, "Notes", null) } }
                                item { BuiltInTile("Calculator", Icons.Filled.Calculate, EmeraldMint) { handleCloudLaunch(InternalCloudApp.CALCULATOR.packageId, "Calculator", null) } }
                                item { BuiltInTile("Monitor", Icons.Filled.DeveloperBoard, CyberCyan) { handleCloudLaunch(InternalCloudApp.DEVICE_INFO.packageId, "Monitor", null) } }
                                item { BuiltInTile("Root Check", Icons.Filled.AdminPanelSettings, ErrorRed) { handleCloudLaunch(InternalCloudApp.ROOT_CHECK.packageId, "Root Check", null) } }
                                item { BuiltInTile("Profiles", Icons.Filled.Tune, EmeraldMint) { handleCloudLaunch(InternalCloudApp.PROFILES.packageId, "Profiles", null) } }
                                items(page1Shortcuts, key = { "p1_${it.id}" }) { sc ->
                                    val app = appByPkg[sc.packageName]
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { handleCloudLaunch(sc.packageName, sc.label, sc.id) }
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

                // Page Indicators + Drawer Handle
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
            }

            // Bottom Dock — STRICTLY ISOLATED (Zero host redirects!)
            if (safeProfile.showDock && activeInternalApp == null) {
                Surface(
                    color = Color.Black.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockIcon("Phone", Icons.Filled.Phone, EmeraldMint, "dock_phone") {
                            handleCloudLaunch("sn.internal.dialer", "Phone", null)
                        }
                        DockIcon("Apps", Icons.Filled.Apps, ElectricBlueBright, "dock_apps") {
                            showDrawer = true
                        }
                        DockIcon("Files", Icons.Filled.Folder, RealmeAmber, "dock_files") {
                            handleCloudLaunch(InternalCloudApp.FILES.packageId, "Files", null)
                        }
                        DockIcon("Browser", Icons.Filled.Language, CyberCyan, "dock_browser") {
                            handleCloudLaunch("sn.internal.browser", "Browser", null)
                        }
                        DockIcon("Settings", Icons.Filled.Settings, Color(0xFF93C5FD), "dock_settings") {
                            handleCloudLaunch(InternalCloudApp.SETTINGS.packageId, "Settings", null)
                        }
                    }
                }
            }

            // Internal 3-Button Android Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        when {
                            openFolderName != null -> openFolderName = null
                            showDrawer -> showDrawer = false
                            activeInternalApp != null -> activeInternalApp = null
                            showShade -> showShade = false
                            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
                            else -> onNavigate(LocalNavDestination.PROFILES)
                        }
                    },
                    modifier = Modifier.testTag("cloud_nav_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                }
                IconButton(
                    onClick = {
                        openFolderName = null
                        showDrawer = false
                        activeInternalApp = null
                        showShade = false
                        scope.launch { pagerState.animateScrollToPage(0) }
                    },
                    modifier = Modifier.testTag("cloud_nav_home")
                ) {
                    Icon(Icons.Filled.Circle, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = {
                        activeInternalApp = null
                        showDrawer = false
                        showShade = false
                        onNavigate(LocalNavDestination.PROFILES)
                    },
                    modifier = Modifier.testTag("cloud_nav_profiles")
                ) {
                    Icon(Icons.Filled.Square, contentDescription = "Switch Profile", tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
        }

        // Quick Settings & Notifications Shade (100% INTERNAL — Zero Host Settings!)
        AnimatedVisibility(
            visible = showShade,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            QuickSettingsShadeOverlay(
                clockTime = clockTime,
                clockDate = clockDate,
                profile = safeProfile,
                state = state,
                shadeNotice = shadeNotice,
                onToggleWifi = {
                    val next = !safeProfile.profileWifiTag
                    onUpdateProfile(safeProfile.copy(profileWifiTag = next))
                    shadeNotice = "Wi-Fi preference saved locally (${if (next) "ON" else "OFF"}). Host Android Wi-Fi is isolated."
                },
                onToggleBluetooth = {
                    val next = !safeProfile.profileBluetoothTag
                    onUpdateProfile(safeProfile.copy(profileBluetoothTag = next))
                    shadeNotice = "Bluetooth preference saved locally (${if (next) "ON" else "OFF"}). Host Bluetooth is isolated."
                },
                onToggleTorch = onToggleTorch,
                onOpenInternalDisplay = {
                    showShade = false
                    activeInternalApp = InternalCloudApp.SETTINGS
                },
                onToggleSound = {
                    val next = !safeProfile.soundEnabled
                    onUpdateProfile(safeProfile.copy(soundEnabled = next))
                    shadeNotice = "Cloud Phone sound preference: ${if (next) "ON" else "Muted"}."
                },
                onToggleAirplane = {
                    val next = !safeProfile.profileAirplaneTag
                    onUpdateProfile(safeProfile.copy(profileAirplaneTag = next))
                    shadeNotice = "Airplane UI flag: ${if (next) "ON" else "OFF"}. Host cellular radio is not altered."
                },
                onToggleBatterySaver = {
                    val next = !safeProfile.batterySaverMode
                    onUpdateProfile(safeProfile.copy(batterySaverMode = next, brightnessPercent = if (next) 55 else 100))
                    shadeNotice = "Internal Battery Saver dim mode: ${if (next) "ON (55% brightness)" else "OFF"}."
                },
                onOpenInternalSettings = {
                    showShade = false
                    activeInternalApp = InternalCloudApp.SETTINGS
                },
                onOpenRoot = {
                    showShade = false
                    activeInternalApp = InternalCloudApp.ROOT_CHECK
                },
                onOpenMonitor = {
                    showShade = false
                    activeInternalApp = InternalCloudApp.DEVICE_INFO
                },
                onDismiss = {
                    shadeNotice = null
                    showShade = false
                }
            )
        }

        // Per-Profile App Drawer Overlay (Zero host app launches!)
        AnimatedVisibility(
            visible = showDrawer,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            AppDrawerOverlay(
                profileName = safeProfile.name,
                externalApps = state.installedApps,
                onLaunchInternal = { app ->
                    handleCloudLaunch(app.packageId, app.label, null)
                },
                onClickExternal = { ext ->
                    handleCloudLaunch(ext.packageName, ext.label, null)
                },
                onPinExternal = { ext ->
                    onAddShortcut(ext, pagerState.currentPage, null)
                },
                onClose = { showDrawer = false }
            )
        }

        // Real Internal Brightness Dim Overlay (controlled by Cloud Phone Settings slider)
        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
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
                    text = if (folderKey == "__SN_TOOLS__") "SN Internal Tools" else folderKey,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (folderKey == "__SN_TOOLS__") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderActionRow("Cloud Phone Settings", Icons.Filled.Settings, ElectricBlueBright) {
                            handleCloudLaunch(InternalCloudApp.SETTINGS.packageId, "Settings", null)
                        }
                        FolderActionRow("Isolated Profile Files", Icons.Filled.Folder, RealmeAmber) {
                            handleCloudLaunch(InternalCloudApp.FILES.packageId, "Files", null)
                        }
                        FolderActionRow("Root Verification Manager", Icons.Filled.AdminPanelSettings, ErrorRed) {
                            handleCloudLaunch(InternalCloudApp.ROOT_CHECK.packageId, "Root Check", null)
                        }
                        FolderActionRow("Live Hardware Monitor", Icons.Filled.DeveloperBoard, CyberCyan) {
                            handleCloudLaunch(InternalCloudApp.DEVICE_INFO.packageId, "Monitor", null)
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
                                    .clickable { handleCloudLaunch(sc.packageName, sc.label, sc.id) }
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

    // Strict Isolation "Not Supported" Modal
    blockedOutcome?.let { (notSupported, shortcutId) ->
        NotSupportedIsolationDialog(
            blocked = notSupported,
            canRemoveShortcut = shortcutId != null,
            onRemoveShortcut = {
                if (shortcutId != null) onRemoveShortcut(shortcutId)
                blockedOutcome = null
            },
            onDismiss = { blockedOutcome = null }
        )
    }
}

@Composable
private fun QuickSettingsShadeOverlay(
    clockTime: String,
    clockDate: String,
    profile: LocalDeviceProfileEntity,
    state: SnLocalUiState,
    shadeNotice: String?,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenInternalDisplay: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onOpenInternalSettings: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(clockTime, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text("$clockDate • ${profile.name}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close shade", tint = Color.White)
                }
            }

            if (!shadeNotice.isNullOrBlank()) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(shadeNotice, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(10.dp))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Wi-Fi", if (profile.profileWifiTag) "Profile ON" else "Profile OFF", Icons.Filled.Wifi, profile.profileWifiTag, Modifier.weight(1f), onToggleWifi)
                    QsTile("Bluetooth", if (profile.profileBluetoothTag) "Profile ON" else "Profile OFF", Icons.Filled.Bluetooth, profile.profileBluetoothTag, Modifier.weight(1f), onToggleBluetooth)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Torch", if (state.torchEnabled) "ON" else "OFF", if (state.torchEnabled) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff, state.torchEnabled, Modifier.weight(1f), onToggleTorch)
                    QsTile("Display", "${profile.brightnessPercent}%", Icons.Filled.Brightness6, profile.brightnessPercent < 100, Modifier.weight(1f), onOpenInternalDisplay)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Sound", if (profile.soundEnabled) "ON" else "Muted", if (profile.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, profile.soundEnabled, Modifier.weight(1f), onToggleSound)
                    QsTile("Airplane", if (profile.profileAirplaneTag) "UI ON" else "UI OFF", Icons.Filled.AirplanemodeActive, profile.profileAirplaneTag, Modifier.weight(1f), onToggleAirplane)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QsTile("Battery", if (profile.batterySaverMode) "Dim ON" else "${snap?.battery?.percent ?: 0}%", Icons.Filled.BatterySaver, profile.batterySaverMode, Modifier.weight(1f), onToggleBatterySaver)
                    QsTile("Settings", "Internal", Icons.Filled.Settings, false, Modifier.weight(1f), onOpenInternalSettings)
                }
            }

            if (profile.notificationsEnabled) {
                Text("Profile Status Notifications", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                NotificationCard(
                    title = "Host Hardware Telemetry",
                    body = snap?.let {
                        "${it.specs.model} • Android ${it.specs.androidVersion} • RAM ${it.ram.availableMb} MB free • ${"%.1f".format(it.battery.temperatureC)} °C"
                    } ?: "Reading hardware metrics...",
                    accent = CyberCyan,
                    onClick = onOpenMonitor
                )
                NotificationCard(
                    title = "Root Verification Status",
                    body = state.rootReport?.rootState?.label ?: "Not checked yet",
                    accent = if (state.rootReport?.rootState == LocalRootState.ROOT_ACTIVE) EmeraldMint else RealmeAmber,
                    onClick = onOpenRoot
                )
            }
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
    profileName: String,
    externalApps: List<LocalAppItem>,
    onLaunchInternal: (InternalCloudApp) -> Unit,
    onClickExternal: (LocalAppItem) -> Unit,
    onPinExternal: (LocalAppItem) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredExternal = remember(externalApps, query) {
        externalApps.filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.97f))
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
                placeholder = { Text("Search $profileName drawer") },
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

        Text("Internal Cloud Phone Apps (Isolated)", style = MaterialTheme.typography.labelMedium, color = EmeraldMint)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BuiltInTile("Settings", Icons.Filled.Settings, ElectricBlueBright) { onLaunchInternal(InternalCloudApp.SETTINGS) }
            BuiltInTile("Files", Icons.Filled.Folder, RealmeAmber) { onLaunchInternal(InternalCloudApp.FILES) }
            BuiltInTile("Notes", Icons.Filled.Description, CyberCyan) { onLaunchInternal(InternalCloudApp.NOTES) }
            BuiltInTile("Calculator", Icons.Filled.Calculate, EmeraldMint) { onLaunchInternal(InternalCloudApp.CALCULATOR) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BuiltInTile("Monitor", Icons.Filled.DeveloperBoard, CyberCyan) { onLaunchInternal(InternalCloudApp.DEVICE_INFO) }
            BuiltInTile("Root Check", Icons.Filled.AdminPanelSettings, ErrorRed) { onLaunchInternal(InternalCloudApp.ROOT_CHECK) }
            BuiltInTile("Profiles", Icons.Filled.Tune, EmeraldMint) { onLaunchInternal(InternalCloudApp.PROFILES) }
        }

        Text(
            text = "External Host Apps (Blocked in Sandbox — Tap shows info)",
            style = MaterialTheme.typography.labelSmall,
            color = RealmeAmber
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredExternal, key = { it.packageName }) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onClickExternal(app) }
                        .padding(4.dp)
                ) {
                    AppDrawableIcon(drawable = app.icon, fallbackLabel = app.label, size = 44.dp)
                    Spacer(Modifier.height(3.dp))
                    Text(app.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = "+ Pin",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        modifier = Modifier.clickable { onPinExternal(app) }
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
private fun BuiltInTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    tag: String? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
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
private fun DockIcon(label: String, icon: ImageVector, accent: Color, tag: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(tag)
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
