package com.example.ui.components

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.DeviceCatalog
import com.example.data.model.InstalledVirtualAppEntity
import com.example.data.model.PerformanceProfile
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.VirtualAppId
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CoralRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldMint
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
import com.example.util.HostAppTransferHelper
import com.example.util.HostBatteryTelemetry
import com.example.util.HostMemoryTelemetry
import com.example.util.HostNetworkTelemetry
import com.example.util.HostTelemetryHelper
import com.example.util.InstalledHostApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class PreviewLauncherApp(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val iconTint: Color,
    val badgeBg: Color = Color.White,
    val onClick: () -> Unit,
    val onPin: (() -> Unit)? = null
)

@Composable
fun VirtualPhoneViewport(
    phone: CloudPhoneEntity,
    customCloudApps: List<CustomCloudAppEntity>,
    installedAppsFlow: Flow<List<InstalledVirtualAppEntity>>,
    hostApps: List<InstalledHostApp>,
    memoryTelemetry: HostMemoryTelemetry,
    notesFlow: Flow<List<CloudNoteEntity>>,
    isCompactMini: Boolean,
    onSelectApp: (VirtualAppId) -> Unit,
    onLaunchUrl: (String) -> Unit,
    onBrowserUrlChanged: (String) -> Unit,
    onInstallPlayApp: (PlayStoreCatalogItem) -> Unit,
    onUninstallPlayApp: (String) -> Unit,
    onChangePerf: (PerformanceProfile) -> Unit,
    onTurboBoost: () -> Unit,
    onUpdateWallpaper: (String, String?) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onPinAppToHome: (String, String, String?) -> Unit,
    modifier: Modifier = Modifier,
    isFullScreen: Boolean = false
) {
    val context = LocalContext.current
    val brand = remember(phone.brand) { DeviceBrand.fromId(phone.brand) }
    val template = remember(phone.modelId) { DeviceCatalog.findById(phone.modelId) }
    val perf = remember(phone.performanceMode) { PerformanceProfile.fromId(phone.performanceMode) }
    val activeApp = remember(phone.activeAppId) { VirtualAppId.fromId(phone.activeAppId) }
    val installedPlayApps by installedAppsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val hostAppMap = remember(hostApps) { hostApps.associateBy { it.packageName } }

    // Real host mobile internet & battery telemetry polled smoothly
    var networkTelemetry by remember {
        mutableStateOf(HostTelemetryHelper.readNetworkTelemetry(context))
    }
    var batteryTelemetry by remember {
        mutableStateOf(HostTelemetryHelper.readBatteryTelemetry(context))
    }
    var brightness by remember(phone.id) { mutableFloatStateOf(1f) }
    var isBrowserAppMode by remember(phone.id) { mutableStateOf(false) }

    LaunchedEffect(context) {
        while (true) {
            networkTelemetry = HostTelemetryHelper.readNetworkTelemetry(context)
            batteryTelemetry = HostTelemetryHelper.readBatteryTelemetry(context)
            delay(10_000L)
        }
    }

    val launchAsApp: (String) -> Unit = remember(onLaunchUrl) {
        { url ->
            isBrowserAppMode = true
            onLaunchUrl(url)
        }
    }

    val openBuiltIn: (VirtualAppId) -> Unit = remember(onSelectApp) {
        { appId ->
            if (appId == VirtualAppId.BROWSER) {
                isBrowserAppMode = false
            }
            onSelectApp(appId)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06080E))
    ) {
        // Edge-to-edge Android 14 Wallpaper
        WallpaperBackground(
            wallpaperKey = phone.wallpaperKey,
            customUri = phone.customWallpaperUri,
            brand = brand,
            modifier = Modifier
                .fillMaxSize()
                .alpha(
                    when {
                        phone.customWallpaperUri != null -> if (activeApp == VirtualAppId.HOME) 0.92f else 0.35f
                        activeApp == VirtualAppId.HOME -> 0.72f
                        else -> 0.22f
                    }
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF080C1A).copy(alpha = if (activeApp == VirtualAppId.HOME) 0.28f else 0.88f),
                            Color(0xFF070A12).copy(alpha = if (activeApp == VirtualAppId.HOME) 0.56f else 0.95f)
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Android 14 Status Bar (real host internet & battery telemetry)
            VirtualStatusBar(
                phone = phone,
                brand = brand,
                perf = perf,
                networkTelemetry = networkTelemetry,
                batteryTelemetry = batteryTelemetry,
                isCompactMini = isCompactMini,
                isFullScreen = isFullScreen
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeApp) {
                    VirtualAppId.HOME -> PreviewStyleHomeLauncher(
                        phone = phone,
                        brand = brand,
                        installedPlayApps = installedPlayApps,
                        customCloudApps = customCloudApps,
                        hostAppMap = hostAppMap,
                        isCompactMini = isCompactMini,
                        onOpenApp = openBuiltIn,
                        onLaunchUrl = launchAsApp,
                        onPinAppToHome = onPinAppToHome
                    )
                    VirtualAppId.PLAY_STORE -> VirtualPlayStoreApp(
                        brand = brand,
                        installedApps = installedPlayApps,
                        hostApps = hostApps,
                        isCompactMini = isCompactMini,
                        onInstall = onInstallPlayApp,
                        onUninstall = onUninstallPlayApp,
                        onOpenAppUrl = launchAsApp
                    )
                    VirtualAppId.BROWSER -> VirtualBrowserApp(
                        phone = phone,
                        userAgent = template.userAgent,
                        isCompactMini = isCompactMini,
                        appMode = isBrowserAppMode,
                        onToggleAppMode = { isBrowserAppMode = !isBrowserAppMode },
                        onUrlCommitted = onLaunchUrl,
                        onUrlVisited = onBrowserUrlChanged,
                        onPinCurrentSite = { title, url ->
                            onPinAppToHome(VirtualAppId.BROWSER.id, title, url)
                        }
                    )
                    VirtualAppId.DIALER -> VirtualDialerApp(
                        phone = phone,
                        brand = brand,
                        isCompactMini = isCompactMini
                    )
                    VirtualAppId.APPS -> VirtualAppDrawer(
                        installedPlayApps = installedPlayApps,
                        customCloudApps = customCloudApps,
                        hostApps = hostApps,
                        hostAppMap = hostAppMap,
                        isCompactMini = isCompactMini,
                        onOpenBuiltIn = openBuiltIn,
                        onLaunchUrl = launchAsApp,
                        onTransferHostApp = { hostApp ->
                            onInstallPlayApp(HostAppTransferHelper.toTransferItem(hostApp))
                        },
                        onPinWebApp = { name, url ->
                            onPinAppToHome(VirtualAppId.BROWSER.id, name, url)
                        }
                    )
                    VirtualAppId.NOTES -> VirtualNotesApp(
                        notesFlow = notesFlow,
                        brand = brand,
                        isCompactMini = isCompactMini,
                        onAddNote = onAddNote,
                        onDeleteNote = onDeleteNote
                    )
                    VirtualAppId.CALCULATOR -> VirtualCalculatorApp(
                        brand = brand,
                        isCompactMini = isCompactMini
                    )
                    VirtualAppId.CLOCK -> VirtualClockApp(
                        brand = brand,
                        isCompactMini = isCompactMini
                    )
                    VirtualAppId.CALENDAR -> VirtualCalendarApp(
                        brand = brand,
                        isCompactMini = isCompactMini
                    )
                    VirtualAppId.FILES -> VirtualFilesApp(
                        phone = phone,
                        brand = brand,
                        installedApps = installedPlayApps,
                        hostAppMap = hostAppMap,
                        notesFlow = notesFlow,
                        isCompactMini = isCompactMini,
                        onOpenNotes = { openBuiltIn(VirtualAppId.NOTES) },
                        onOpenApp = { app -> launchAsApp(app.url) }
                    )
                    VirtualAppId.BOOST -> VirtualSettingsApp(
                        phone = phone,
                        brand = brand,
                        templateChipset = template.chipset,
                        perf = perf,
                        memoryTelemetry = memoryTelemetry,
                        networkTelemetry = networkTelemetry,
                        batteryTelemetry = batteryTelemetry,
                        installedApps = installedPlayApps,
                        hostAppMap = hostAppMap,
                        brightness = brightness,
                        isCompactMini = isCompactMini,
                        onBrightnessChange = { brightness = it },
                        onChangePerf = onChangePerf,
                        onTurboBoost = onTurboBoost,
                        onOpenWallpaper = { openBuiltIn(VirtualAppId.WALLPAPER) },
                        onUninstallApp = onUninstallPlayApp,
                        onOpenApp = { app -> launchAsApp(app.url) }
                    )
                    VirtualAppId.WALLPAPER -> VirtualWallpaperApp(
                        phone = phone,
                        brand = brand,
                        isCompactMini = isCompactMini,
                        onUpdateWallpaper = onUpdateWallpaper
                    )
                    VirtualAppId.SANDBOX_APP -> VirtualSandboxApp(
                        phone = phone,
                        brand = brand,
                        installedApps = installedPlayApps,
                        hostAppMap = hostAppMap,
                        isCompactMini = isCompactMini,
                        onOpenInCloudBrowser = launchAsApp,
                        onBackHome = { openBuiltIn(VirtualAppId.HOME) }
                    )
                }
            }

            // Realistic Android 14 Bottom Navigation / Gesture Bar
            VirtualGestureNavBar(
                brand = brand,
                isCompactMini = isCompactMini,
                isFullScreen = isFullScreen,
                activeApp = activeApp,
                onBack = {
                    if (activeApp != VirtualAppId.HOME) {
                        openBuiltIn(VirtualAppId.HOME)
                    }
                },
                onHome = { openBuiltIn(VirtualAppId.HOME) },
                onRecents = { openBuiltIn(VirtualAppId.APPS) }
            )
        }

        // Working in-cloud display brightness dimmer controlled by Settings -> Display
        if (brightness < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.72f)))
            )
        }
    }
}

@Composable
private fun WallpaperBackground(
    wallpaperKey: String,
    customUri: String?,
    brand: DeviceBrand,
    modifier: Modifier = Modifier
) {
    if (!customUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(customUri),
            contentDescription = "Custom virtual phone wallpaper",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }

    when (wallpaperKey) {
        "xos_wave" -> Image(
            painter = painterResource(id = R.drawable.img_wallpaper_xos_1795454506891),
            contentDescription = "Infinix XOS 14 wallpaper",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "realme_prism" -> Image(
            painter = painterResource(id = R.drawable.img_wallpaper_realme_1795454506827),
            contentDescription = "Realme UI 5.0 wallpaper",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        else -> Box(
            modifier = modifier.background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF090E1D),
                        brand.accentColor.copy(alpha = 0.25f),
                        Color(0xFF0A1228)
                    )
                )
            )
        )
    }
}

@Composable
private fun VirtualStatusBar(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    perf: PerformanceProfile,
    networkTelemetry: HostNetworkTelemetry,
    batteryTelemetry: HostBatteryTelemetry,
    isCompactMini: Boolean,
    isFullScreen: Boolean
) {
    var clockText by remember { mutableStateOf("6:41") }

    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("h:mm", Locale.getDefault())
        while (true) {
            clockText = fmt.format(Date())
            delay(15_000L)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isFullScreen) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
            .padding(
                horizontal = if (isCompactMini) 10.dp else 18.dp,
                vertical = if (isCompactMini) 4.dp else 8.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = clockText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isCompactMini) 9.sp else 12.sp
                ),
                color = Color.White
            )
            Text(
                text = "14",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isCompactMini) 7.sp else 9.sp),
                color = brand.accentColor,
                modifier = Modifier
                    .border(0.8.dp, brand.accentColor.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
            )
            if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) {
                Icon(
                    imageVector = Icons.Filled.Sync,
                    contentDescription = "Mirror Sync Active",
                    tint = InfinixGreen,
                    modifier = Modifier.size(if (isCompactMini) 9.dp else 12.dp)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!isCompactMini) {
                Text(
                    text = if (!networkTelemetry.isConnected) {
                        "Offline"
                    } else if (networkTelemetry.isWifi) {
                        "${perf.refreshRateHz}Hz"
                    } else if (networkTelemetry.isCellular) {
                        "4G/5G • ${perf.refreshRateHz}Hz"
                    } else {
                        "${brand.displayName} ${perf.refreshRateHz}Hz"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (networkTelemetry.isConnected) SkyAzure else CoralRose
                )
            }
            if (!networkTelemetry.isConnected) {
                Icon(
                    imageVector = Icons.Filled.SignalWifiOff,
                    contentDescription = "No Internet",
                    tint = CoralRose,
                    modifier = Modifier.size(if (isCompactMini) 10.dp else 14.dp)
                )
            } else {
                if (networkTelemetry.isWifi) {
                    Icon(
                        imageVector = Icons.Filled.Wifi,
                        contentDescription = "Wi-Fi Connected",
                        tint = CyberCyan,
                        modifier = Modifier.size(if (isCompactMini) 10.dp else 14.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Filled.SignalCellularAlt,
                    contentDescription = if (networkTelemetry.isCellular) "Mobile Data Connected" else "Signal Ready",
                    tint = InfinixGreen,
                    modifier = Modifier.size(if (isCompactMini) 10.dp else 14.dp)
                )
            }
            Icon(
                imageVector = if (batteryTelemetry.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryFull,
                contentDescription = if (batteryTelemetry.isCharging) "Charging" else "Battery",
                tint = when {
                    batteryTelemetry.isCharging -> InfinixGreen
                    batteryTelemetry.percent <= 20 -> CoralRose
                    else -> Color.White
                },
                modifier = Modifier.size(if (isCompactMini) 10.dp else 14.dp)
            )
            if (!isCompactMini) {
                Text(
                    text = "${batteryTelemetry.percent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (batteryTelemetry.isCharging) InfinixGreen else Color.White
                )
            }
        }
    }
}

@Composable
private fun PreviewStyleHomeLauncher(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    installedPlayApps: List<InstalledVirtualAppEntity>,
    customCloudApps: List<CustomCloudAppEntity>,
    hostAppMap: Map<String, InstalledHostApp>,
    isCompactMini: Boolean,
    onOpenApp: (VirtualAppId) -> Unit,
    onLaunchUrl: (String) -> Unit,
    onPinAppToHome: (String, String, String?) -> Unit
) {
    var dateText by remember { mutableStateOf("") }
    var bigClockText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val dFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        val tFmt = SimpleDateFormat("h:mm", Locale.getDefault())
        while (true) {
            val now = Date()
            dateText = dFmt.format(now)
            bigClockText = tFmt.format(now)
            delay(15_000L)
        }
    }

    val coreApps = remember(phone.id) {
        listOf(
            PreviewLauncherApp(
                key = "pin_gmail",
                label = "Gmail",
                icon = Icons.Filled.Email,
                iconTint = Color.White,
                badgeBg = Color(0xFFEA4335),
                onClick = { onLaunchUrl("https://mail.google.com") }
            ),
            PreviewLauncherApp(
                key = "pin_clock",
                label = "Clock",
                icon = Icons.Filled.AccessTime,
                iconTint = Color.White,
                badgeBg = Color(0xFF3B82F6),
                onClick = { onOpenApp(VirtualAppId.CLOCK) }
            ),
            PreviewLauncherApp(
                key = "pin_photos",
                label = "Photos",
                icon = Icons.Filled.Photo,
                iconTint = Color.White,
                badgeBg = Color(0xFF10B981),
                onClick = { onOpenApp(VirtualAppId.WALLPAPER) }
            ),
            PreviewLauncherApp(
                key = "app_calendar",
                label = "Calendar",
                icon = Icons.Filled.CalendarMonth,
                iconTint = Color.White,
                badgeBg = Color(0xFF0EA5E9),
                onClick = { onOpenApp(VirtualAppId.CALENDAR) }
            ),
            PreviewLauncherApp(
                key = "app_settings",
                label = "Settings",
                icon = Icons.Filled.Settings,
                iconTint = Color.White,
                badgeBg = Color(0xFF8B5CF6),
                onClick = { onOpenApp(VirtualAppId.BOOST) }
            ),
            PreviewLauncherApp(
                key = "app_files",
                label = "Files",
                icon = Icons.Filled.Folder,
                iconTint = Color.White,
                badgeBg = Color(0xFF06B6D4),
                onClick = { onOpenApp(VirtualAppId.FILES) }
            ),
            PreviewLauncherApp(
                key = "app_maps",
                label = "Maps",
                icon = Icons.Filled.LocationOn,
                iconTint = Color.White,
                badgeBg = Color(0xFF22C55E),
                onClick = { onLaunchUrl("https://maps.google.com") }
            ),
            PreviewLauncherApp(
                key = "app_calc",
                label = "Calculator",
                icon = Icons.Filled.Calculate,
                iconTint = Color.White,
                badgeBg = Color(0xFF7C3AED),
                onClick = { onOpenApp(VirtualAppId.CALCULATOR) }
            ),
            PreviewLauncherApp(
                key = "app_youtube",
                label = "YouTube",
                icon = Icons.Filled.PlayArrow,
                iconTint = Color.White,
                badgeBg = Color(0xFFFF1744),
                onClick = { onLaunchUrl("https://m.youtube.com") }
            ),
            PreviewLauncherApp(
                key = "app_transfer",
                label = "Transfer",
                icon = Icons.Filled.DriveFileMove,
                iconTint = ObsidianBg,
                badgeBg = CyberCyan,
                onClick = { onOpenApp(VirtualAppId.PLAY_STORE) }
            ),
            PreviewLauncherApp(
                key = "app_drawer",
                label = "All Apps",
                icon = Icons.Filled.Apps,
                iconTint = ObsidianBg,
                badgeBg = brand.accentColor,
                onClick = { onOpenApp(VirtualAppId.APPS) }
            )
        )
    }

    val dockApps = remember(phone.id) {
        listOf(
            PreviewLauncherApp(
                key = "dock_phone",
                label = "Phone",
                icon = Icons.Filled.Call,
                iconTint = Color.White,
                badgeBg = Color(0xFF00C853),
                onClick = { onOpenApp(VirtualAppId.DIALER) }
            ),
            PreviewLauncherApp(
                key = "dock_chrome",
                label = "Chrome",
                icon = Icons.Filled.Language,
                iconTint = Color.White,
                badgeBg = Color(0xFF2563EB),
                onClick = { onOpenApp(VirtualAppId.BROWSER) },
                onPin = { onPinAppToHome(VirtualAppId.BROWSER.id, "Chrome", phone.browserUrl) }
            ),
            PreviewLauncherApp(
                key = "dock_play",
                label = "Play Store",
                icon = Icons.Filled.Shop,
                iconTint = ObsidianBg,
                badgeBg = Color(0xFF00E676),
                onClick = { onOpenApp(VirtualAppId.PLAY_STORE) }
            ),
            PreviewLauncherApp(
                key = "dock_notes",
                label = "Notes",
                icon = Icons.Filled.EditNote,
                iconTint = Color.White,
                badgeBg = Color(0xFFFF9100),
                onClick = { onOpenApp(VirtualAppId.NOTES) }
            ),
            PreviewLauncherApp(
                key = "dock_camera",
                label = "Camera",
                icon = Icons.Filled.CameraAlt,
                iconTint = Color.White,
                badgeBg = Color(0xFFF59E0B),
                onClick = { onOpenApp(VirtualAppId.WALLPAPER) }
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isCompactMini) 8.dp else 16.dp)
    ) {
        // Real Android 14 At-a-Glance Clock Widget (hidden in tiny Mini windows)
        if (!isCompactMini) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp)
                    .clickable { onOpenApp(VirtualAppId.CLOCK) }
            ) {
                Text(
                    text = bigClockText,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1).sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "$dateText  •  ${phone.osSkin}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Google Search Pill
        Surface(
            color = Color(0xFF1A2033).copy(alpha = 0.86f),
            shape = CircleShape,
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(listOf(SkyAzure.copy(alpha = 0.45f), NeonPink.copy(alpha = 0.35f)))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompactMini) 28.dp else 46.dp)
                .clip(CircleShape)
                .clickable { onOpenApp(VirtualAppId.BROWSER) }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isCompactMini) 10.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "G",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (isCompactMini) 13.sp else 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = SkyAzure
                    )
                    if (!isCompactMini) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Search Google or type URL",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD0D7EA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactMini) 6.dp else 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voice Search",
                        tint = CyberCyan,
                        modifier = Modifier.size(if (isCompactMini) 13.dp else 19.dp)
                    )
                    Icon(
                        imageVector = Icons.Filled.CenterFocusStrong,
                        contentDescription = "Google Lens",
                        tint = RealmeAmber,
                        modifier = Modifier.size(if (isCompactMini) 13.dp else 19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(if (isCompactMini) 8.dp else 14.dp))

        // 4-Column Android 14 App Grid (with real logos for transferred mobile apps)
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 8.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isCompactMini) 4.dp else 8.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            items(coreApps, key = { it.key }) { item ->
                CircularAndroidAppTile(
                    label = item.label,
                    icon = item.icon,
                    iconTint = item.iconTint,
                    badgeBg = item.badgeBg,
                    isCompactMini = isCompactMini,
                    onClick = item.onClick
                )
            }

            if (installedPlayApps.isNotEmpty()) {
                item(span = { GridItemSpan(4) }) {
                    Text(
                        text = "Cloud & Transferred Apps",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isCompactMini) 8.sp else 11.sp
                        ),
                        color = brand.accentColor.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isCompactMini) 1.dp else 3.dp)
                    )
                }
            }

            // Installed Play Store & Transferred Mobile Apps (shows REAL logo & REAL name)
            items(
                installedPlayApps.filter { !it.name.equals("YouTube", ignoreCase = true) },
                key = { "installed_circle_${it.id}" }
            ) { app ->
                val hostMatch = HostAppTransferHelper.extractPackageName(app.appKey)?.let { hostAppMap[it] }
                CircularWebBadgeTile(
                    name = app.name,
                    badgeColor = Color(app.badgeColorHex),
                    hostApp = hostMatch,
                    isCompactMini = isCompactMini,
                    onClick = { onLaunchUrl(app.url) }
                )
            }

            // Custom Cloud Apps
            items(
                customCloudApps.filter { custom ->
                    installedPlayApps.none { it.name.equals(custom.name, ignoreCase = true) } &&
                        !custom.name.equals("YouTube", ignoreCase = true)
                },
                key = { "custom_circle_${it.id}" }
            ) { app ->
                CircularWebBadgeTile(
                    name = app.name,
                    badgeColor = Color(app.badgeColorHex),
                    hostApp = null,
                    isCompactMini = isCompactMini,
                    onClick = { onLaunchUrl(app.url) }
                )
            }
        }

        // Pinned Android 14 Bottom Dock
        Surface(
            color = Color(0xFF0E1322).copy(alpha = 0.72f),
            shape = RoundedCornerShape(if (isCompactMini) 14.dp else 24.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (isCompactMini) 4.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isCompactMini) 6.dp else 10.dp, vertical = if (isCompactMini) 5.dp else 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.forEach { dock ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = dock.onClick)
                            .padding(horizontal = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompactMini) 26.dp else 46.dp)
                                .clip(CircleShape)
                                .background(dock.badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = dock.icon,
                                contentDescription = dock.label,
                                tint = dock.iconTint,
                                modifier = Modifier.size(if (isCompactMini) 15.dp else 24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularAndroidAppTile(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    badgeBg: Color,
    isCompactMini: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (isCompactMini) 32.dp else 54.dp)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(if (isCompactMini) 18.dp else 28.dp)
            )
        }
        Spacer(modifier = Modifier.height(if (isCompactMini) 2.dp else 5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isCompactMini) 7.5.sp else 11.sp,
                lineHeight = if (isCompactMini) 9.sp else 13.sp
            ),
            color = Color(0xFFF1F3F4),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CircularWebBadgeTile(
    name: String,
    badgeColor: Color,
    hostApp: InstalledHostApp?,
    isCompactMini: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
        HostAppIcon(
            hostApp = hostApp,
            fallbackLabel = name,
            fallbackColor = badgeColor,
            size = if (isCompactMini) 32.dp else 54.dp
        )
        Spacer(modifier = Modifier.height(if (isCompactMini) 2.dp else 5.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (isCompactMini) 7.5.sp else 11.sp,
                lineHeight = if (isCompactMini) 9.sp else 13.sp
            ),
            color = Color(0xFFF1F3F4),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VirtualGestureNavBar(
    brand: DeviceBrand,
    isCompactMini: Boolean,
    isFullScreen: Boolean,
    activeApp: VirtualAppId,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onRecents: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = if (activeApp == VirtualAppId.HOME) 0.42f else 0.78f))
            .then(if (isFullScreen) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
            .padding(vertical = if (isCompactMini) 4.dp else 8.dp, horizontal = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (isCompactMini) 24.dp else 44.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (activeApp == VirtualAppId.HOME) Color.Gray else Color.White,
                modifier = Modifier.size(if (isCompactMini) 14.dp else 20.dp)
            )
        }

        // Android 14 Gesture Pill (Tap for Home)
        Box(
            modifier = Modifier
                .width(if (isCompactMini) 64.dp else 118.dp)
                .height(if (isCompactMini) 18.dp else 32.dp)
                .clickable(onClick = onHome),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(if (isCompactMini) 56.dp else 108.dp)
                    .height(if (isCompactMini) 3.dp else 4.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f))
            )
        }

        Box(
            modifier = Modifier
                .size(if (isCompactMini) 24.dp else 44.dp)
                .clip(CircleShape)
                .clickable(onClick = onRecents),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = "All Apps",
                tint = brand.accentColor,
                modifier = Modifier.size(if (isCompactMini) 14.dp else 20.dp)
            )
        }
    }
}

@Composable
private fun VirtualPlayStoreApp(
    brand: DeviceBrand,
    installedApps: List<InstalledVirtualAppEntity>,
    hostApps: List<InstalledHostApp>,
    isCompactMini: Boolean,
    onInstall: (PlayStoreCatalogItem) -> Unit,
    onUninstall: (String) -> Unit,
    onOpenAppUrl: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Cloud Store, 1 = From Mobile
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Social", "Video", "Games", "Productivity")

    val installedKeys = remember(installedApps) { installedApps.map { it.appKey }.toSet() }
    val filteredCatalog = remember(query, selectedCategory) {
        DeviceCatalog.playStoreCatalog.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.name.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true)
            val matchesCat = selectedCategory == "All" ||
                item.category.equals(selectedCategory, ignoreCase = true)
            matchesQuery && matchesCat
        }
    }
    val filteredHostApps = remember(hostApps, query) {
        hostApps.filter {
            query.isBlank() ||
                it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B111E))
            .padding(if (isCompactMini) 7.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 6.dp else 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Shop,
                    contentDescription = "Play Store",
                    tint = Color(0xFF00E676),
                    modifier = Modifier.size(if (isCompactMini) 16.dp else 22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Play Store",
                    style = if (isCompactMini) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            // Opens Play Store strictly INSIDE Cloud Phone Browser (never leaves to host app)
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenAppUrl("https://play.google.com/store/apps") }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = "Open Web Store inside Cloud",
                        tint = CyberCyan,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isCompactMini) "Web" else "Cloud Web",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }

        // Switch between Store Catalog and Transfer from Mobile
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Cloud Store" to 0, "From Mobile (${hostApps.size})" to 1).forEach { (label, idx) ->
                val selected = activeTab == idx
                Surface(
                    color = if (selected) brand.accentColor else ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activeTab = idx }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = if (isCompactMini) 6.dp else 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) ObsidianBg else Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    if (activeTab == 0) "Search cloud apps & games..." else "Search mobile apps to transfer...",
                    fontSize = if (isCompactMini) 10.sp else 13.sp
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("play_store_search")
        )

        if (activeTab == 0) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    val selected = selectedCategory == cat
                    Surface(
                        color = if (selected) Color(0xFF00E676) else ObsidianSurfaceVariant,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedCategory = cat }
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) ObsidianBg else Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 6.dp else 8.dp)
            ) {
                items(filteredCatalog, key = { it.appKey }) { item ->
                    val isInstalled = installedKeys.contains(item.appKey)
                    val badge = Color(item.badgeColorHex)
                    Surface(
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isInstalled) Color(0xFF00E676).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(if (isCompactMini) 7.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCompactMini) 32.dp else 44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, badge, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.name.take(2).uppercase(),
                                    color = badge,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = if (isCompactMini) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    color = Color.White,
                                    style = if (isCompactMini) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.category} • ${item.rating} • ${item.sizeLabel}",
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isCompactMini) 8.sp else 10.sp),
                                    maxLines = 1
                                )
                            }
                            if (isInstalled) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        color = brand.accentColor,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onOpenAppUrl(item.url) }
                                    ) {
                                        Text(
                                            text = "Open",
                                            color = ObsidianBg,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    if (!isCompactMini) {
                                        IconButton(
                                            onClick = { onUninstall(item.appKey) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Uninstall ${item.name}",
                                                tint = Color(0xFFFF6B6B),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    color = Color(0xFF00E676),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onInstall(item) }
                                        .testTag("install_${item.appKey}")
                                ) {
                                    Text(
                                        text = "Install",
                                        color = ObsidianBg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                color = InfinixGreen.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = InfinixGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Transferred apps keep real name & logo inside Cloud Phone and NEVER open your real phone app.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isCompactMini) 8.sp else 10.5.sp),
                        color = Color.White
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 6.dp else 8.dp)
            ) {
                items(filteredHostApps, key = { "transfer_${it.packageName}" }) { hostApp ->
                    val appKey = HostAppTransferHelper.appKeyForHost(hostApp.packageName)
                    val isAdded = installedKeys.contains(appKey)
                    val targetUrl = remember(hostApp.packageName, hostApp.label) {
                        HostAppTransferHelper.resolveCloudUrl(hostApp.packageName, hostApp.label)
                    }
                    Surface(
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isAdded) InfinixGreen.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(if (isCompactMini) 7.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HostAppIcon(
                                hostApp = hostApp,
                                fallbackLabel = hostApp.label,
                                fallbackColor = CyberCyan,
                                size = if (isCompactMini) 32.dp else 44.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hostApp.label,
                                    color = Color.White,
                                    style = if (isCompactMini) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isAdded) "Added • Isolated in Cloud" else hostApp.packageName,
                                    color = if (isAdded) InfinixGreen else Color.Gray,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isCompactMini) 8.sp else 10.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isAdded) {
                                Surface(
                                    color = brand.accentColor,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenAppUrl(targetUrl) }
                                ) {
                                    Text(
                                        text = "Open",
                                        color = ObsidianBg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = CyberCyan,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onInstall(HostAppTransferHelper.toTransferItem(hostApp)) }
                                ) {
                                    Text(
                                        text = "Transfer",
                                        color = ObsidianBg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualDialerApp(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    isCompactMini: Boolean
) {
    var number by remember(phone.id) { mutableStateOf("") }
    var isCalling by remember(phone.id) { mutableStateOf(false) }
    var callSeconds by remember(phone.id) { mutableIntStateOf(0) }
    var isMuted by remember(phone.id) { mutableStateOf(false) }
    var isSpeaker by remember(phone.id) { mutableStateOf(false) }

    LaunchedEffect(isCalling) {
        if (isCalling) {
            callSeconds = 0
            while (isCalling) {
                delay(1000L)
                callSeconds += 1
            }
        }
    }

    if (isCalling) {
        // 100% In-Cloud Call Screen — NEVER opens host phone dialer!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A1428), brand.accentColor.copy(alpha = 0.16f), Color(0xFF070A12))
                    )
                )
                .padding(if (isCompactMini) 12.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(if (isCompactMini) 8.dp else 28.dp))
                Surface(
                    color = brand.accentColor.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(if (isCompactMini) 48.dp else 84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            tint = brand.accentColor,
                            modifier = Modifier.size(if (isCompactMini) 24.dp else 40.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = number,
                    style = if (isCompactMini) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cloud Line • %02d:%02d".format(callSeconds / 60, callSeconds % 60),
                    style = MaterialTheme.typography.labelLarge,
                    color = InfinixGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Isolated inside ${phone.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = if (isMuted) CyberCyan else ObsidianSurfaceVariant,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(if (isCompactMini) 40.dp else 56.dp)
                        .clip(CircleShape)
                        .clickable { isMuted = !isMuted }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Mute",
                            tint = if (isMuted) ObsidianBg else Color.White
                        )
                    }
                }
                Surface(
                    color = CoralRose,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(if (isCompactMini) 48.dp else 66.dp)
                        .clip(CircleShape)
                        .clickable { isCalling = false }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(if (isCompactMini) 24.dp else 30.dp)
                        )
                    }
                }
                Surface(
                    color = if (isSpeaker) InfinixGreen else ObsidianSurfaceVariant,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(if (isCompactMini) 40.dp else 56.dp)
                        .clip(CircleShape)
                        .clickable { isSpeaker = !isSpeaker }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speaker",
                            tint = if (isSpeaker) ObsidianBg else Color.White
                        )
                    }
                }
            }
        }
        return
    }

    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isCompactMini) 8.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = if (isCompactMini) 6.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = number.ifEmpty { "Enter number" },
                    style = if (isCompactMini) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                    color = if (number.isEmpty()) Color.Gray else Color.White,
                    maxLines = 1
                )
                IconButton(
                    onClick = { if (number.isNotEmpty()) number = number.dropLast(1) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        tint = CoralRose,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 4.dp else 10.dp)) {
            keys.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactMini) 5.dp else 12.dp)
                ) {
                    row.forEach { digit ->
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(if (isCompactMini) 30.dp else 54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { if (number.length < 18) number += digit }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = digit,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                if (number.isNotBlank()) {
                    isCalling = true
                }
            },
            enabled = number.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = InfinixGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompactMini) 34.dp else 52.dp)
        ) {
            Icon(Icons.Filled.Call, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Call Inside Cloud", color = ObsidianBg, fontWeight = FontWeight.Bold)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun VirtualBrowserApp(
    phone: CloudPhoneEntity,
    userAgent: String,
    isCompactMini: Boolean,
    appMode: Boolean,
    onToggleAppMode: () -> Unit,
    onUrlCommitted: (String) -> Unit,
    onUrlVisited: (String) -> Unit,
    onPinCurrentSite: (String, String) -> Unit
) {
    val context = LocalContext.current
    var urlInput by remember(phone.id) { mutableStateOf(phone.browserUrl) }
    var currentTitle by remember(phone.id) { mutableStateOf("Chrome") }
    var loadProgress by remember(phone.id) { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var blockedNotice by remember(phone.id) { mutableStateOf<String?>(null) }

    val webView = remember(phone.id) {
        WebView(context).apply {
            val webViewInstance = this
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(webViewInstance, true)
            }
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                javaScriptCanOpenWindowsAutomatically = true
                setSupportMultipleWindows(false)
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                userAgentString = userAgent
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val target = request?.url?.toString() ?: return false
                    return if (target.startsWith("http://") || target.startsWith("https://")) {
                        blockedNotice = null
                        false
                    } else {
                        // NEVER launch host phone apps from inside Cloud Phone!
                        val fallback = HostAppTransferHelper.extractIntentFallbackUrl(target)
                        if (fallback != null) {
                            blockedNotice = null
                            view?.loadUrl(fallback)
                        } else {
                            blockedNotice = "Blocked external redirect — staying inside Cloud Phone"
                        }
                        true
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    CookieManager.getInstance().flush()
                    if (!url.isNullOrBlank()) {
                        urlInput = url
                        onUrlVisited(url)
                    }
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    loadProgress = newProgress
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank()) currentTitle = title
                }
            }
            loadUrl(phone.browserUrl)
        }
    }

    LaunchedEffect(phone.browserUrl) {
        val loaded = webView.url
        if (loaded != null && loaded != phone.browserUrl && phone.browserUrl.startsWith("http")) {
            urlInput = phone.browserUrl
            webView.loadUrl(phone.browserUrl)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            CookieManager.getInstance().flush()
            webView.stopLoading()
            webView.destroy()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (appMode) {
            // Native-style minimal app header (hides browser URL bar chrome)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0F1C))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (webView.canGoBack()) webView.goBack() },
                    enabled = canGoBack,
                    modifier = Modifier.size(if (isCompactMini) 24.dp else 36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (canGoBack) Color.White else Color.Gray.copy(alpha = 0.5f),
                        modifier = Modifier.size(if (isCompactMini) 13.dp else 16.dp)
                    )
                }
                Text(
                    text = currentTitle.ifBlank { "Cloud App" },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (isCompactMini) 10.sp else 13.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = { webView.reload() },
                    modifier = Modifier.size(if (isCompactMini) 24.dp else 36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reload",
                        tint = CyberCyan,
                        modifier = Modifier.size(if (isCompactMini) 13.dp else 16.dp)
                    )
                }
                if (!isCompactMini) {
                    IconButton(
                        onClick = onToggleAppMode,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Show address bar",
                            tint = SkyAzure,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { onPinCurrentSite(currentTitle.take(14), urlInput) },
                    modifier = Modifier.size(if (isCompactMini) 24.dp else 36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = "Pin app to Home Screen",
                        tint = RealmeAmber,
                        modifier = Modifier.size(if (isCompactMini) 13.dp else 16.dp)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (webView.canGoBack()) webView.goBack() },
                    enabled = canGoBack,
                    modifier = Modifier.size(if (isCompactMini) 24.dp else 38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (canGoBack) Color.White else Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (!isCompactMini) {
                    IconButton(
                        onClick = { if (webView.canGoForward()) webView.goForward() },
                        enabled = canGoForward,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (canGoForward) Color.White else Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (isCompactMini) 24.dp else 34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianSurfaceVariant)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            fontSize = if (isCompactMini) 10.sp else 13.sp
                        ),
                        cursorBrush = SolidColor(CyberCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                val target = if (urlInput.startsWith("http")) urlInput else "https://$urlInput"
                                webView.loadUrl(target)
                                onUrlCommitted(target)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                IconButton(
                    onClick = { webView.reload() },
                    modifier = Modifier.size(if (isCompactMini) 24.dp else 38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reload",
                        tint = CyberCyan,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (!isCompactMini) {
                    IconButton(
                        onClick = onToggleAppMode,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CenterFocusStrong,
                            contentDescription = "Full-screen app view",
                            tint = InfinixGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { onPinCurrentSite(currentTitle.take(14), urlInput) },
                    modifier = Modifier.size(if (isCompactMini) 24.dp else 38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = "Pin site to Home Screen",
                        tint = RealmeAmber,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = CyberCyan,
                trackColor = ObsidianSurfaceVariant
            )
        }

        if (blockedNotice != null) {
            Surface(
                color = InfinixGreen.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = blockedNotice!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = InfinixGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "OK",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { blockedNotice = null }
                            .padding(horizontal = 6.dp)
                    )
                }
            }
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun VirtualAppDrawer(
    installedPlayApps: List<InstalledVirtualAppEntity>,
    customCloudApps: List<CustomCloudAppEntity>,
    hostApps: List<InstalledHostApp>,
    hostAppMap: Map<String, InstalledHostApp>,
    isCompactMini: Boolean,
    onOpenBuiltIn: (VirtualAppId) -> Unit,
    onLaunchUrl: (String) -> Unit,
    onTransferHostApp: (InstalledHostApp) -> Unit,
    onPinWebApp: (String, String) -> Unit
) {
    val installedKeys = remember(installedPlayApps) { installedPlayApps.map { it.appKey }.toSet() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(if (isCompactMini) 8.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cloud & Transferred Apps (${installedPlayApps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF00E676),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { onOpenBuiltIn(VirtualAppId.PLAY_STORE) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Filled.Shop, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Store", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E676))
                }
            }
        }

        items(installedPlayApps, key = { "drawer_play_${it.id}" }) { app ->
            val hostMatch = HostAppTransferHelper.extractPackageName(app.appKey)?.let { hostAppMap[it] }
            Surface(
                color = ObsidianSurface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchUrl(app.url) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HostAppIcon(
                        hostApp = hostMatch,
                        fallbackLabel = app.name,
                        fallbackColor = Color(app.badgeColorHex),
                        size = 36.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.name, color = Color.White, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (hostMatch != null) "Transferred • Isolated in Cloud" else app.category,
                            color = if (hostMatch != null) InfinixGreen else Color.Gray,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { onPinWebApp(app.name, app.url) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pin ${app.name} to Home",
                            tint = RealmeAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        if (customCloudApps.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Custom Web Apps",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberCyan
                )
            }
            items(customCloudApps, key = { "drawer_web_${it.id}" }) { app ->
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLaunchUrl(app.url) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HostAppIcon(
                            hostApp = null,
                            fallbackLabel = app.name,
                            fallbackColor = Color(app.badgeColorHex),
                            size = 34.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, color = Color.White, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                            Text(app.category, color = Color.Gray, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        IconButton(
                            onClick = { onPinWebApp(app.name, app.url) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pin ${app.name} to Home",
                                tint = RealmeAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DriveFileMove, contentDescription = null, tint = InfinixGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Transfer from Mobile (${hostApps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InfinixGreen
                )
            }
            Text(
                text = "Tap Transfer to copy real name & logo inside Cloud Phone. Never opens your real phone app.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        items(hostApps.take(25), key = { it.packageName }) { hostApp ->
            val appKey = HostAppTransferHelper.appKeyForHost(hostApp.packageName)
            val isAdded = installedKeys.contains(appKey)
            val targetUrl = remember(hostApp.packageName, hostApp.label) {
                HostAppTransferHelper.resolveCloudUrl(hostApp.packageName, hostApp.label)
            }
            Surface(
                color = ObsidianSurfaceVariant.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isAdded) {
                            onLaunchUrl(targetUrl)
                        } else {
                            onTransferHostApp(hostApp)
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HostAppIcon(
                        hostApp = hostApp,
                        fallbackLabel = hostApp.label,
                        fallbackColor = InfinixGreen,
                        size = 34.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = hostApp.label,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (isAdded) "OPEN CLOUD" else "TRANSFER",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAdded) InfinixGreen else CyberCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VirtualNotesApp(
    notesFlow: Flow<List<CloudNoteEntity>>,
    brand: DeviceBrand,
    isCompactMini: Boolean,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val notes by notesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isCompactMini) 8.dp else 14.dp)
    ) {
        Text(
            text = "Saved Phone Notes & Files",
            style = MaterialTheme.typography.titleMedium,
            color = brand.accentColor
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Note title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                placeholder = { Text("Write note...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = {
                    onAddNote(title, body)
                    title = ""
                    body = ""
                },
                modifier = Modifier
                    .size(44.dp)
                    .background(brand.accentColor, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Save note", tint = ObsidianBg)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(notes, key = { it.id }) { note ->
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(note.title, color = Color.White, style = MaterialTheme.typography.labelLarge)
                            if (note.content.isNotBlank()) {
                                Text(note.content, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = Color(0xFFFF6B6B))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualCalculatorApp(
    brand: DeviceBrand,
    isCompactMini: Boolean
) {
    var display by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun applyOp(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b != 0.0) a / b else 0.0
        else -> b
    }

    fun formatNum(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else "%.4f".format(value).trimEnd('0').trimEnd('.')
    }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                storedValue = null
                pendingOp = null
                resetNext = false
            }
            "+", "-", "×", "÷" -> {
                val curr = display.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOp != null && !resetNext) {
                    val res = applyOp(storedValue!!, curr, pendingOp!!)
                    storedValue = res
                    display = formatNum(res)
                } else {
                    storedValue = curr
                }
                pendingOp = key
                resetNext = true
            }
            "=" -> {
                val curr = display.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOp != null) {
                    val res = applyOp(storedValue!!, curr, pendingOp!!)
                    display = formatNum(res)
                    storedValue = null
                    pendingOp = null
                    resetNext = true
                }
            }
            else -> {
                display = if (resetNext || display == "0") {
                    resetNext = false
                    if (key == ".") "0." else key
                } else {
                    if (key == "." && display.contains(".")) display else display + key
                }
            }
        }
    }

    val rows = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", "=", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isCompactMini) 7.dp else 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = display,
                style = if (isCompactMini) MaterialTheme.typography.titleLarge else MaterialTheme.typography.displaySmall,
                color = Color.White,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (isCompactMini) 8.dp else 18.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 4.dp else 10.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactMini) 4.dp else 10.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("+", "-", "×", "÷", "=", "C")
                        Surface(
                            color = if (key == "=") brand.accentColor else if (isOp) ObsidianSurfaceVariant else ObsidianSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(if (isCompactMini) 30.dp else 54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onKey(key) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    color = if (key == "=") ObsidianBg else if (isOp) brand.accentColor else Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualWallpaperApp(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    isCompactMini: Boolean,
    onUpdateWallpaper: (String, String?) -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateWallpaper("custom", uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isCompactMini) 8.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Android 14 Themes & Photos",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WallpaperChoiceCard(
                title = "Infinix XOS 14",
                selected = phone.wallpaperKey == "xos_wave" && phone.customWallpaperUri == null,
                accent = InfinixGreen,
                modifier = Modifier.weight(1f),
                onClick = { onUpdateWallpaper("xos_wave", null) }
            )
            WallpaperChoiceCard(
                title = "Realme UI 5.0",
                selected = phone.wallpaperKey == "realme_prism" && phone.customWallpaperUri == null,
                accent = RealmeAmber,
                modifier = Modifier.weight(1f),
                onClick = { onUpdateWallpaper("realme_prism", null) }
            )
        }
        Button(
            onClick = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = brand.accentColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = ObsidianBg)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pick Gallery Wallpaper", color = ObsidianBg, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WallpaperChoiceCard(
    title: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else Color.Gray.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
            Text(
                text = title,
                color = if (selected) accent else Color.White,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}
