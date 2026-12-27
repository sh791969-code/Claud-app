package com.example.local.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.local.LocalNavDestination
import com.example.local.SnLocalUiState
import com.example.local.data.PinnedLocalAppEntity
import com.example.local.system.CloudAppLaunchOutcome
import com.example.local.system.CloudPhoneIsolationPolicy
import com.example.local.system.InternalCloudApp
import com.example.local.system.LocalAppItem
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class InternalTileShortcut(
    val label: String,
    val app: InternalCloudApp,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun SnLocalPhoneScreen(
    state: SnLocalUiState,
    pinnedApps: List<PinnedLocalAppEntity>,
    onLaunchApp: (LocalAppItem) -> Unit = {},
    onLaunchPackage: (String, String) -> Unit = { _, _ -> },
    onOpenSetting: (String, String) -> Unit = { _, _ -> },
    onNavigate: (LocalNavDestination) -> Unit
) {
    var showDrawer by remember { mutableStateOf(false) }
    var clock by remember { mutableStateOf("00:00") }
    var dateText by remember { mutableStateOf("") }
    var blocked by remember { mutableStateOf<CloudAppLaunchOutcome.NotSupported?>(null) }

    LaunchedEffect(Unit) {
        val tFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
        while (true) {
            val now = Date()
            clock = tFmt.format(now)
            dateText = dFmt.format(now)
            delay(15_000L)
        }
    }

    val internalTiles = remember {
        listOf(
            InternalTileShortcut("Settings", InternalCloudApp.SETTINGS, Icons.Filled.Settings, ElectricBlueBright),
            InternalTileShortcut("Files", InternalCloudApp.FILES, Icons.Filled.Folder, RealmeAmber),
            InternalTileShortcut("Notes", InternalCloudApp.NOTES, Icons.Filled.Description, CyberCyan),
            InternalTileShortcut("Calc", InternalCloudApp.CALCULATOR, Icons.Filled.Calculate, EmeraldMint),
            InternalTileShortcut("Monitor", InternalCloudApp.DEVICE_INFO, Icons.Filled.DeveloperBoard, CyberCyan),
            InternalTileShortcut("Root", InternalCloudApp.ROOT_CHECK, Icons.Filled.AdminPanelSettings, RealmeAmber),
            InternalTileShortcut("Profiles", InternalCloudApp.PROFILES, Icons.Filled.Apps, EmeraldMint)
        )
    }

    val iconMap = remember(state.installedApps) {
        state.installedApps.associateBy { it.packageName }
    }

    val handleInternalNav: (InternalCloudApp) -> Unit = { app ->
        when (app) {
            InternalCloudApp.FILES -> onNavigate(LocalNavDestination.FILES)
            InternalCloudApp.DEVICE_INFO -> onNavigate(LocalNavDestination.DEVICE_INFO)
            InternalCloudApp.ROOT_CHECK -> onNavigate(LocalNavDestination.ROOT)
            InternalCloudApp.PROFILES -> onNavigate(LocalNavDestination.PROFILES)
            InternalCloudApp.SETTINGS -> onNavigate(LocalNavDestination.PHONE)
            else -> onNavigate(LocalNavDestination.PHONE)
        }
    }

    val handleExternalClick: (String, String) -> Unit = { pkg, label ->
        val outcome = CloudPhoneIsolationPolicy.resolveLaunch(pkg, label)
        if (outcome is CloudAppLaunchOutcome.NotSupported) {
            blocked = outcome
        } else if (outcome is CloudAppLaunchOutcome.OpenInternal) {
            handleInternalNav(outcome.app)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Surface(
            color = EmeraldMint.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Isolated Local Cloud Phone Interface — never launches host Android apps or host Settings.",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldMint,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }

        if (showDrawer) {
            Text(
                text = "Profile App Drawer (${state.installedApps.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.installedApps, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { handleExternalClick(app.packageName, app.label) }
                            .padding(vertical = 4.dp)
                    ) {
                        AppDrawableIcon(drawable = app.icon, fallbackLabel = app.label, size = 48.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ObsidianCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(clock, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light), color = Color.White)
                        Text(dateText, style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                    }
                }

                Text(
                    text = "Internal Cloud Phone Apps",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(170.dp)
                ) {
                    items(internalTiles, key = { it.label }) { item ->
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ObsidianCardBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { handleInternalNav(item.app) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(item.icon, contentDescription = item.label, tint = item.color, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                }

                Text(
                    text = "Pinned External Shortcuts (${pinnedApps.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(pinnedApps, key = { it.packageName }) { pinned ->
                        val match = iconMap[pinned.packageName]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { handleExternalClick(pinned.packageName, pinned.label) }
                                .padding(4.dp)
                        ) {
                            AppDrawableIcon(drawable = match?.icon, fallbackLabel = pinned.label, size = 46.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(pinned.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (showDrawer) showDrawer = false else onNavigate(LocalNavDestination.PROFILES) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                IconButton(onClick = { onNavigate(LocalNavDestination.FILES) }) {
                    Icon(Icons.Filled.Folder, contentDescription = "File Manager", tint = RealmeAmber)
                }
                IconButton(onClick = { showDrawer = false }) {
                    Icon(Icons.Filled.Home, contentDescription = "Local Home", tint = ElectricBlueBright)
                }
                IconButton(onClick = { showDrawer = !showDrawer }) {
                    Icon(Icons.Filled.Apps, contentDescription = "App Drawer", tint = CyberCyan)
                }
                IconButton(onClick = { onNavigate(LocalNavDestination.PHONE) }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Cloud Phone Settings", tint = Color.White)
                }
            }
        }
    }

    blocked?.let { outcome ->
        NotSupportedIsolationDialog(
            blocked = outcome,
            canRemoveShortcut = false,
            onRemoveShortcut = {},
            onDismiss = { blocked = null }
        )
    }
}
