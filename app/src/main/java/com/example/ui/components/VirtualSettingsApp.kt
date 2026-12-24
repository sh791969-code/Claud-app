package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.InstalledVirtualAppEntity
import com.example.data.model.PerformanceProfile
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
import com.example.util.HostBatteryTelemetry
import com.example.util.HostMemoryTelemetry
import com.example.util.HostNetworkTelemetry
import com.example.util.InstalledHostApp

enum class SettingsPage(val title: String) {
    ROOT("Settings"),
    NETWORK("Network & internet"),
    BLUETOOTH("Connected devices"),
    DISPLAY("Display & brightness"),
    SOUND("Sound & vibration"),
    APPS("Apps"),
    NOTIFICATIONS("Notifications"),
    BATTERY("Battery"),
    STORAGE("Storage & RAM"),
    SECURITY("Security & privacy"),
    ABOUT("System & about phone")
}

private data class SettingsMenuEntry(
    val page: SettingsPage,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconBg: Color
)

@Composable
fun VirtualSettingsApp(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    templateChipset: String,
    perf: PerformanceProfile,
    memoryTelemetry: HostMemoryTelemetry,
    networkTelemetry: HostNetworkTelemetry,
    batteryTelemetry: HostBatteryTelemetry,
    installedApps: List<InstalledVirtualAppEntity>,
    hostAppMap: Map<String, InstalledHostApp>,
    brightness: Float,
    isCompactMini: Boolean,
    onBrightnessChange: (Float) -> Unit,
    onChangePerf: (PerformanceProfile) -> Unit,
    onTurboBoost: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onUninstallApp: (String) -> Unit,
    onOpenApp: (InstalledVirtualAppEntity) -> Unit
) {
    var currentPage by remember(phone.id) { mutableStateOf(SettingsPage.ROOT) }
    var searchQuery by remember(phone.id) { mutableStateOf("") }

    // Interactive in-cloud setting states
    var airplaneMode by remember(phone.id) { mutableStateOf(false) }
    var dataSaver by remember(phone.id) { mutableStateOf(false) }
    var cloudHotspot by remember(phone.id) { mutableStateOf(false) }
    var bluetoothEnabled by remember(phone.id) { mutableStateOf(true) }
    var nfcEnabled by remember(phone.id) { mutableStateOf(false) }
    var darkAmoled by remember(phone.id) { mutableStateOf(true) }
    var screenTimeout by remember(phone.id) { mutableStateOf("2 minutes") }
    var mediaVol by remember(phone.id) { mutableFloatStateOf(0.75f) }
    var callVol by remember(phone.id) { mutableFloatStateOf(0.8f) }
    var ringVol by remember(phone.id) { mutableFloatStateOf(0.65f) }
    var alarmVol by remember(phone.id) { mutableFloatStateOf(0.85f) }
    var vibrateOnCall by remember(phone.id) { mutableStateOf(true) }
    var touchSounds by remember(phone.id) { mutableStateOf(true) }
    var dndEnabled by remember(phone.id) { mutableStateOf(false) }
    var lockNotifications by remember(phone.id) { mutableStateOf(true) }
    var batterySaver by remember(phone.id) { mutableStateOf(false) }
    var adaptiveBattery by remember(phone.id) { mutableStateOf(true) }
    var appLockEnabled by remember(phone.id) { mutableStateOf(false) }
    var isolateContainer by remember(phone.id) { mutableStateOf(true) }
    var developerOptions by remember(phone.id) { mutableStateOf(false) }

    val menuItems = listOf(
        SettingsMenuEntry(
            page = SettingsPage.NETWORK,
            title = "Network & internet",
            subtitle = if (airplaneMode) "Airplane mode ON" else "${networkTelemetry.transportLabel}${if (networkTelemetry.isConnected && networkTelemetry.downstreamMbps > 0) " • ~${networkTelemetry.downstreamMbps} Mbps" else ""}",
            icon = Icons.Filled.Wifi,
            iconBg = SkyAzure
        ),
        SettingsMenuEntry(
            page = SettingsPage.BLUETOOTH,
            title = "Connected devices",
            subtitle = if (bluetoothEnabled) "Bluetooth ON • Cloud Sync" else "Bluetooth OFF",
            icon = Icons.Filled.Bluetooth,
            iconBg = Color(0xFF3B82F6)
        ),
        SettingsMenuEntry(
            page = SettingsPage.DISPLAY,
            title = "Display & brightness",
            subtitle = "${(brightness * 100).toInt()}% • ${perf.refreshRateHz}Hz • Dark",
            icon = Icons.Filled.Brightness6,
            iconBg = RealmeAmber
        ),
        SettingsMenuEntry(
            page = SettingsPage.SOUND,
            title = "Sound & vibration",
            subtitle = if (dndEnabled) "Do Not Disturb ON" else "Media ${(mediaVol * 100).toInt()}% • Ring ${(ringVol * 100).toInt()}%",
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            iconBg = NeonPink
        ),
        SettingsMenuEntry(
            page = SettingsPage.APPS,
            title = "Apps",
            subtitle = "${installedApps.size} cloud & transferred apps",
            icon = Icons.Filled.Apps,
            iconBg = EmeraldMint
        ),
        SettingsMenuEntry(
            page = SettingsPage.NOTIFICATIONS,
            title = "Notifications",
            subtitle = if (dndEnabled) "Silenced (DND)" else "App notifications & alerts",
            icon = Icons.Filled.Notifications,
            iconBg = CoralRose
        ),
        SettingsMenuEntry(
            page = SettingsPage.BATTERY,
            title = "Battery",
            subtitle = "${batteryTelemetry.percent}%${if (batteryTelemetry.isCharging) " • Charging" else ""} • ${batteryTelemetry.temperatureC}°C",
            icon = Icons.Filled.BatteryFull,
            iconBg = InfinixGreen
        ),
        SettingsMenuEntry(
            page = SettingsPage.STORAGE,
            title = "Storage & RAM",
            subtitle = "${memoryTelemetry.availableRamMb} MB free RAM • ${phone.storageGb} GB",
            icon = Icons.Filled.Storage,
            iconBg = CyberCyan
        ),
        SettingsMenuEntry(
            page = SettingsPage.SECURITY,
            title = "Security & privacy",
            subtitle = "Isolated container • Redirect blocker ON",
            icon = Icons.Filled.Lock,
            iconBg = AuroraPurple
        ),
        SettingsMenuEntry(
            page = SettingsPage.ABOUT,
            title = "System & about phone",
            subtitle = "${phone.modelName} • ${phone.androidVersion}",
            icon = Icons.Filled.Info,
            iconBg = SolarGold
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A12))
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 8.dp, vertical = if (isCompactMini) 6.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentPage != SettingsPage.ROOT) {
                IconButton(onClick = { currentPage = SettingsPage.ROOT }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = Color.White
                    )
                }
            }
            Text(
                text = currentPage.title,
                style = if (isCompactMini) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = if (currentPage == SettingsPage.ROOT) 10.dp else 4.dp)
            )
        }

        when (currentPage) {
            SettingsPage.ROOT -> {
                val filtered = menuItems.filter {
                    searchQuery.isBlank() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.subtitle.contains(searchQuery, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(if (isCompactMini) 8.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search settings...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = brand.accentColor,
                                unfocusedBorderColor = ObsidianCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(filtered, key = { it.page.name }) { entry ->
                        Surface(
                            color = ObsidianSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, entry.iconBg.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { currentPage = entry.page }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = if (isCompactMini) 9.dp else 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCompactMini) 34.dp else 42.dp)
                                        .clip(CircleShape)
                                        .background(entry.iconBg.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = entry.icon,
                                        contentDescription = entry.title,
                                        tint = entry.iconBg,
                                        modifier = Modifier.size(if (isCompactMini) 18.dp else 22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = entry.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.Gray)
                            }
                        }
                    }
                }
            }

            SettingsPage.NETWORK -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        color = if (networkTelemetry.isConnected && !airplaneMode) InfinixGreen.copy(alpha = 0.14f) else CoralRose.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (networkTelemetry.isConnected && !airplaneMode) InfinixGreen else CoralRose
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Host Mobile Internet Bridge",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (networkTelemetry.isConnected && !airplaneMode) InfinixGreen else CoralRose,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (airplaneMode) "Airplane Mode Active" else networkTelemetry.transportLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Metered: ${if (networkTelemetry.isMetered) "Yes (Mobile/Limited)" else "No (Unmetered Wi-Fi)"} • Link: ~${networkTelemetry.downstreamMbps} Mbps",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                item { SettingsToggleRow("Airplane mode", "Disconnect cloud network preview", airplaneMode) { airplaneMode = it } }
                item { SettingsToggleRow("Use real phone internet", "Share host Wi-Fi / 4G / 5G with Cloud Phone", !airplaneMode) { airplaneMode = !it } }
                item { SettingsToggleRow("Data Saver", "Reduce background web image/media usage", dataSaver) { dataSaver = it } }
                item { SettingsToggleRow("Virtual Hotspot", "Bridge status inside Cloud Phone", cloudHotspot) { cloudHotspot = it } }
            }

            SettingsPage.BLUETOOTH -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SettingsToggleRow("Bluetooth", "Virtual device pairing", bluetoothEnabled) { bluetoothEnabled = it } }
                item { SettingsToggleRow("NFC", "Contactless toggle", nfcEnabled) { nfcEnabled = it } }
                item {
                    Surface(color = ObsidianSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Mirror Sync Link", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) "Linked • Group ${phone.syncGroupId}" else "Standalone Cloud Phone",
                                color = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) InfinixGreen else TextSecondary,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            SettingsPage.DISPLAY -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(color = ObsidianSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Brightness (${(brightness * 100).toInt()}%)", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = brightness,
                                onValueChange = onBrightnessChange,
                                valueRange = 0.25f..1f,
                                colors = SliderDefaults.colors(thumbColor = RealmeAmber, activeTrackColor = RealmeAmber)
                            )
                        }
                    }
                }
                item {
                    Surface(color = ObsidianSurface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Screen Refresh Rate", color = Color.White, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PerformanceProfile.entries) { option ->
                                    val selected = option == perf
                                    Surface(
                                        color = if (selected) brand.accentColor else ObsidianSurfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onChangePerf(option) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Speed,
                                                contentDescription = null,
                                                tint = if (selected) ObsidianBg else brand.accentColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = option.label,
                                                color = if (selected) ObsidianBg else Color.White,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { SettingsToggleRow("Dark AMOLED Theme", "High-contrast dark interface", darkAmoled) { darkAmoled = it } }
                item {
                    Surface(color = ObsidianSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Screen Timeout: $screenTimeout", color = Color.White, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("30 sec", "1 min", "2 minutes", "10 minutes")) { t ->
                                    Surface(
                                        color = if (screenTimeout == t) CyberCyan else ObsidianSurfaceVariant,
                                        shape = CircleShape,
                                        modifier = Modifier.clip(CircleShape).clickable { screenTimeout = t }
                                    ) {
                                        Text(
                                            text = t,
                                            color = if (screenTimeout == t) ObsidianBg else Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = onOpenWallpaper, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = brand.accentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wallpaper & Themes", color = Color.White)
                    }
                }
            }

            SettingsPage.SOUND -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SettingsSliderCard("Media volume", mediaVol, NeonPink) { mediaVol = it } }
                item { SettingsSliderCard("Call volume", callVol, InfinixGreen) { callVol = it } }
                item { SettingsSliderCard("Ring volume", ringVol, SkyAzure) { ringVol = it } }
                item { SettingsSliderCard("Alarm volume", alarmVol, RealmeAmber) { alarmVol = it } }
                item { SettingsToggleRow("Vibrate for calls", "Haptic alerts on virtual calls", vibrateOnCall) { vibrateOnCall = it } }
                item { SettingsToggleRow("Touch sounds", "Subtle click feedback", touchSounds) { touchSounds = it } }
            }

            SettingsPage.NOTIFICATIONS -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SettingsToggleRow("Do Not Disturb", "Silence alerts inside Cloud Phone", dndEnabled) { dndEnabled = it } }
                item { SettingsToggleRow("Lock screen alerts", "Show preview badges on home", lockNotifications) { lockNotifications = it } }
                item {
                    Surface(color = ObsidianSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Notification Privacy", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Isolated from your real phone notification shade.", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            SettingsPage.APPS -> SettingsAppsPage(
                installedApps = installedApps,
                hostAppMap = hostAppMap,
                onOpenApp = onOpenApp,
                onUninstallApp = onUninstallApp
            )

            SettingsPage.BATTERY -> SettingsBatteryPage(
                batteryTelemetry = batteryTelemetry,
                batterySaver = batterySaver,
                adaptiveBattery = adaptiveBattery,
                onToggleSaver = { batterySaver = it },
                onToggleAdaptive = { adaptiveBattery = it }
            )

            SettingsPage.STORAGE -> SettingsStoragePage(
                phone = phone,
                brand = brand,
                installedAppsCount = installedApps.size,
                memoryTelemetry = memoryTelemetry,
                onTurboBoost = onTurboBoost
            )

            SettingsPage.SECURITY -> SettingsSecurityPage(
                appLockEnabled = appLockEnabled,
                isolateContainer = isolateContainer,
                onToggleAppLock = { appLockEnabled = it },
                onToggleIsolate = { isolateContainer = it }
            )

            SettingsPage.ABOUT -> SettingsAboutPage(
                phone = phone,
                brand = brand,
                templateChipset = templateChipset,
                networkTelemetry = networkTelemetry,
                developerOptions = developerOptions,
                onToggleDevOptions = { developerOptions = it }
            )
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingsSliderCard(
    label: String,
    value: Float,
    color: Color,
    onValueChange: (Float) -> Unit
) {
    Surface(color = ObsidianSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("${(value * 100).toInt()}%", color = color, style = MaterialTheme.typography.labelMedium)
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color)
            )
        }
    }
}
