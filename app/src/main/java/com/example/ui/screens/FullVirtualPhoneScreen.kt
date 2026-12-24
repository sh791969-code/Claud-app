package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.InstalledVirtualAppEntity
import com.example.data.model.PerformanceProfile
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.VirtualAppId
import com.example.ui.components.VirtualPhoneViewport
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.util.HostMemoryTelemetry
import com.example.util.InstalledHostApp
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

@Composable
fun FullVirtualPhoneScreen(
    phone: CloudPhoneEntity,
    customCloudApps: List<CustomCloudAppEntity>,
    installedAppsFlow: Flow<List<InstalledVirtualAppEntity>>,
    hostApps: List<InstalledHostApp>,
    memoryTelemetry: HostMemoryTelemetry,
    notesFlow: Flow<List<CloudNoteEntity>>,
    onBackToFleet: () -> Unit,
    onMinimizeToMiniDesktop: () -> Unit,
    onFloatOutsideApp: () -> Unit,
    onCopyPhone: () -> Unit,
    onToggleMirrorSync: () -> Unit,
    onPinToHomeScreen: (String?, String?, String?) -> Unit,
    onSelectApp: (VirtualAppId) -> Unit,
    onLaunchUrl: (String) -> Unit,
    onBrowserUrlChanged: (String) -> Unit,
    onInstallPlayApp: (PlayStoreCatalogItem) -> Unit,
    onUninstallPlayApp: (String) -> Unit,
    onChangePerf: (PerformanceProfile) -> Unit,
    onTurboBoost: () -> Unit,
    onUpdateWallpaper: (String, String?) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val brand = DeviceBrand.fromId(phone.brand)
    val activeApp = VirtualAppId.fromId(phone.activeAppId)
    var showControlMenu by remember { mutableStateOf(false) }

    // Pressing Android Back inside a Cloud Phone app goes back to Cloud Phone Home first;
    // pressing Back from Cloud Phone Home exits to Fleet.
    BackHandler {
        when {
            showControlMenu -> showControlMenu = false
            activeApp != VirtualAppId.HOME -> onSelectApp(VirtualAppId.HOME)
            else -> onBackToFleet()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06080E))
    ) {
        val density = LocalDensity.current
        val maxWpx = with(density) { maxWidth.toPx() }
        val maxHpx = with(density) { maxHeight.toPx() }
        val orbSizePx = with(density) { 48.dp.toPx() }
        var orbX by remember(maxWpx) { mutableFloatStateOf((maxWpx - orbSizePx - with(density) { 10.dp.toPx() }).coerceAtLeast(0f)) }
        var orbY by remember(maxHpx) { mutableFloatStateOf((maxHpx * 0.42f).coerceAtLeast(with(density) { 80.dp.toPx() })) }

        // Edge-to-edge full-screen Cloud Phone — zero outer frame, zero permanent top bar, zero side rail
        VirtualPhoneViewport(
            phone = phone,
            customCloudApps = customCloudApps,
            installedAppsFlow = installedAppsFlow,
            hostApps = hostApps,
            memoryTelemetry = memoryTelemetry,
            notesFlow = notesFlow,
            isCompactMini = false,
            isFullScreen = true,
            onSelectApp = onSelectApp,
            onLaunchUrl = onLaunchUrl,
            onBrowserUrlChanged = onBrowserUrlChanged,
            onInstallPlayApp = onInstallPlayApp,
            onUninstallPlayApp = onUninstallPlayApp,
            onChangePerf = onChangePerf,
            onTurboBoost = onTurboBoost,
            onUpdateWallpaper = onUpdateWallpaper,
            onAddNote = onAddNote,
            onDeleteNote = onDeleteNote,
            onPinAppToHome = { appId, label, url -> onPinToHomeScreen(appId, label, url) },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle draggable Assistive Orb (keeps entire screen unobstructed like a real phone)
        if (!showControlMenu) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF101522).copy(alpha = 0.68f),
                border = BorderStroke(
                    1.2.dp,
                    Brush.linearGradient(
                        listOf(
                            brand.accentColor.copy(alpha = 0.85f),
                            CyberCyan.copy(alpha = 0.7f)
                        )
                    )
                ),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .offset { IntOffset(orbX.roundToInt(), orbY.roundToInt()) }
                    .size(48.dp)
                    .pointerInput(maxWpx, maxHpx) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            orbX = (orbX + dragAmount.x).coerceIn(0f, (maxWpx - orbSizePx).coerceAtLeast(0f))
                            orbY = (orbY + dragAmount.y).coerceIn(
                                with(density) { 48.dp.toPx() },
                                (maxHpx - orbSizePx - with(density) { 64.dp.toPx() }).coerceAtLeast(48f)
                            )
                        }
                    }
                    .clip(CircleShape)
                    .clickable { showControlMenu = true }
                    .testTag("full_phone_assist_orb")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Cloud Phone Controls",
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Translucent backdrop when menu is expanded
        AnimatedVisibility(
            visible = showControlMenu,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .clickable { showControlMenu = false }
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = showControlMenu,
                    enter = scaleIn(initialScale = 0.92f) + fadeIn(),
                    exit = scaleOut(targetScale = 0.92f) + fadeOut()
                ) {
                    Surface(
                        color = ObsidianSurface.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(
                            1.2.dp,
                            Brush.linearGradient(listOf(brand.accentColor, AuroraPurple, CyberCyan))
                        ),
                        shadowElevation = 16.dp,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                            .clickable(enabled = false) {}
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = phone.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${phone.modelName} • ${phone.osSkin} • Isolated",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = brand.accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { showControlMenu = false }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Close controls",
                                        tint = Color.LightGray
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssistActionTile(
                                    label = "Cloud Home",
                                    icon = Icons.Filled.Home,
                                    tint = InfinixGreen,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showControlMenu = false
                                        onSelectApp(VirtualAppId.HOME)
                                    }
                                )
                                AssistActionTile(
                                    label = "Transfer App",
                                    icon = Icons.Filled.DriveFileMove,
                                    tint = CyberCyan,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showControlMenu = false
                                        onSelectApp(VirtualAppId.PLAY_STORE)
                                    }
                                )
                                AssistActionTile(
                                    label = "Exit Fleet",
                                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                                    tint = SkyAzure,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("full_phone_back_button"),
                                    onClick = {
                                        showControlMenu = false
                                        onBackToFleet()
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssistActionTile(
                                    label = "Mini Mode",
                                    icon = Icons.Filled.DesktopWindows,
                                    tint = AuroraPurple,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("minimize_to_mini_desktop_button"),
                                    onClick = {
                                        showControlMenu = false
                                        onMinimizeToMiniDesktop()
                                    }
                                )
                                AssistActionTile(
                                    label = "Float",
                                    icon = Icons.Filled.PictureInPictureAlt,
                                    tint = InfinixGreen,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("full_phone_float_outside_button"),
                                    onClick = {
                                        showControlMenu = false
                                        onFloatOutsideApp()
                                    }
                                )
                                AssistActionTile(
                                    label = "Copy Phone",
                                    icon = Icons.Filled.ContentCopy,
                                    tint = CyberCyan,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("full_phone_copy_button"),
                                    onClick = {
                                        showControlMenu = false
                                        onCopyPhone()
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssistActionTile(
                                    label = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) "Sync ON" else "Sync OFF",
                                    icon = Icons.Filled.Sync,
                                    tint = if (phone.syncGroupId != null && phone.isMirrorSyncEnabled) InfinixGreen else Color.Gray,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        onToggleMirrorSync()
                                    }
                                )
                                AssistActionTile(
                                    label = "Boost",
                                    icon = Icons.Filled.Refresh,
                                    tint = SolarGold,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showControlMenu = false
                                        onTurboBoost()
                                    }
                                )
                                AssistActionTile(
                                    label = "Pin",
                                    icon = Icons.Filled.PushPin,
                                    tint = RealmeAmber,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showControlMenu = false
                                        onPinToHomeScreen(phone.activeAppId, phone.name, null)
                                    }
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
private fun AssistActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = ObsidianBg.copy(alpha = 0.78f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
