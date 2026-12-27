package com.example.platform.ui

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Square
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.local.ui.LocalPillBadge
import com.example.platform.VirtualPhoneRecord
import com.example.platform.VirtualPhoneState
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlatformPhoneShellScreen(
    device: VirtualPhoneRecord?,
    isProviderConnected: Boolean,
    batteryPercent: Int,
    networkLabel: String,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    onStartDevice: (String) -> Unit,
    onSendInput: (deviceId: String, action: String, x: Int?, y: Int?, x2: Int?, y2: Int?, text: String?, keyCode: String?) -> Unit,
    onOpenManager: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var clockText by remember { mutableStateOf(currentClock("HH:mm")) }
    var dateText by remember { mutableStateOf(currentClock("EEE, d MMM")) }
    var showKeyboardDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = currentClock("HH:mm")
            dateText = currentClock("EEE, d MMM")
            delay(15_000L)
        }
    }

    val isLiveStream = isProviderConnected &&
        device != null &&
        device.status == VirtualPhoneState.ONLINE &&
        !device.streamUrl.isNullOrBlank()

    val wallpaperBrush = remember(device?.wallpaperKey) {
        when (device?.wallpaperKey) {
            "midnight_blue" -> Brush.verticalGradient(
                listOf(Color(0xFF04081A), Color(0xFF0A1B45), Color(0xFF030712))
            )
            "electric_grid" -> Brush.verticalGradient(
                listOf(Color(0xFF050B16), Color(0xFF0A274A), Color(0xFF081426))
            )
            else -> Brush.verticalGradient(
                listOf(Color(0xFF060C18), Color(0xFF0B1F3A), Color(0xFF04070F))
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(wallpaperBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Realistic Android Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.38f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = clockText,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (device != null) {
                        LocalPillBadge(
                            text = device.status.label,
                            color = when (device.status) {
                                VirtualPhoneState.ONLINE -> EmeraldMint
                                VirtualPhoneState.STARTING, VirtualPhoneState.STOPPING -> RealmeAmber
                                VirtualPhoneState.ERROR -> ErrorRed
                                VirtualPhoneState.OFFLINE -> TextSecondary
                            }
                        )
                    }
                    Icon(Icons.Filled.Wifi, contentDescription = networkLabel, tint = Color.White, modifier = Modifier.size(15.dp))
                    Icon(Icons.Filled.SignalCellularAlt, contentDescription = "Network", tint = Color.White, modifier = Modifier.size(15.dp))
                    Icon(Icons.Filled.BatteryChargingFull, contentDescription = "Battery", tint = EmeraldMint, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${batteryPercent.coerceIn(0, 100)}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Remote Utility Strip (visible when connected or inspecting a device)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface.copy(alpha = 0.72f))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = device?.let { "${it.name} • ${it.androidVersion}" } ?: "No virtual phone selected",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showKeyboardDialog = true },
                        enabled = isLiveStream,
                        modifier = Modifier.testTag("phone_keyboard_button")
                    ) {
                        Icon(
                            Icons.Filled.Keyboard,
                            contentDescription = "Send text",
                            tint = if (isLiveStream) CyberCyan else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val id = device?.id ?: return@IconButton
                            val clip = context.getSystemService(ClipboardManager::class.java)
                                ?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            if (clip.isNotBlank()) {
                                onSendInput(id, "text", null, null, null, null, clip, null)
                            }
                        },
                        enabled = isLiveStream,
                        modifier = Modifier.testTag("phone_paste_button")
                    ) {
                        Icon(
                            Icons.Filled.ContentPaste,
                            contentDescription = "Paste clipboard",
                            tint = if (isLiveStream) CyberCyan else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { device?.id?.let { onSendInput(it, "key", null, null, null, null, null, "ROTATE") } },
                        enabled = isLiveStream,
                        modifier = Modifier.testTag("phone_rotate_button")
                    ) {
                        Icon(
                            Icons.Filled.ScreenRotation,
                            contentDescription = "Rotate screen",
                            tint = if (isLiveStream) Color.White else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { device?.id?.let { onSendInput(it, "key", null, null, null, null, null, "SYSRQ") } },
                        enabled = isLiveStream,
                        modifier = Modifier.testTag("phone_screenshot_button")
                    ) {
                        Icon(
                            Icons.Filled.CameraAlt,
                            contentDescription = "Screenshot",
                            tint = if (isLiveStream) Color.White else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("phone_fullscreen_button")
                    ) {
                        Icon(
                            if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = "Toggle fullscreen",
                            tint = ElectricBlueBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Main Display Area: Live WebRTC stream when ONLINE, honest standby panel otherwise
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isLiveStream && device != null) {
                    LiveRemoteStreamSurface(
                        streamUrl = device.streamUrl!!,
                        device = device,
                        onSendInput = onSendInput
                    )
                } else {
                    HonestPhoneStandbyView(
                        clockText = clockText,
                        dateText = dateText,
                        device = device,
                        isProviderConnected = isProviderConnected,
                        onStartDevice = onStartDevice,
                        onOpenManager = onOpenManager,
                        onOpenTools = onOpenTools
                    )
                }
            }

            // Bottom Smartphone Dock: Browser | File Manager | Tools | Settings
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                border = BorderStroke(1.dp, ObsidianCardBorder.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockShortcut(
                        label = "Browser",
                        icon = Icons.Filled.Language,
                        accent = ElectricBlueBright,
                        onClick = {
                            if (isLiveStream && device != null) {
                                onSendInput(device.id, "key", null, null, null, null, null, "EXPLORER")
                            } else {
                                onOpenManager()
                            }
                        }
                    )
                    DockShortcut(
                        label = "Files",
                        icon = Icons.Filled.Folder,
                        accent = CyberCyan,
                        onClick = onOpenFiles
                    )
                    DockShortcut(
                        label = "Tools",
                        icon = Icons.Filled.Build,
                        accent = EmeraldMint,
                        onClick = onOpenTools
                    )
                    DockShortcut(
                        label = "Settings",
                        icon = Icons.Filled.Settings,
                        accent = Color(0xFF93C5FD),
                        onClick = onOpenSettings
                    )
                }
            }

            // Realistic Android 3-Button Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (isLiveStream && device != null) {
                            onSendInput(device.id, "key", null, null, null, null, null, "BACK")
                        } else {
                            onOpenManager()
                        }
                    },
                    modifier = Modifier.testTag("nav_bar_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                IconButton(
                    onClick = {
                        if (isLiveStream && device != null) {
                            onSendInput(device.id, "key", null, null, null, null, null, "HOME")
                        } else {
                            onOpenManager()
                        }
                    },
                    modifier = Modifier.testTag("nav_bar_home")
                ) {
                    Icon(Icons.Filled.Circle, contentDescription = "Home", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = {
                        if (isLiveStream && device != null) {
                            onSendInput(device.id, "key", null, null, null, null, null, "APP_SWITCH")
                        } else {
                            onOpenTools()
                        }
                    },
                    modifier = Modifier.testTag("nav_bar_recents")
                ) {
                    Icon(Icons.Filled.Square, contentDescription = "Recent Apps", tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
        }
    }

    if (showKeyboardDialog && device != null) {
        var inputText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showKeyboardDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Send Keyboard Input", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Text to type on ${device.name}") },
                    singleLine = true,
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
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendInput(device.id, "text", null, null, null, null, inputText, null)
                        }
                        showKeyboardDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeyboardDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun HonestPhoneStandbyView(
    clockText: String,
    dateText: String,
    device: VirtualPhoneRecord?,
    isProviderConnected: Boolean,
    onStartDevice: (String) -> Unit,
    onOpenManager: () -> Unit,
    onOpenTools: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = clockText,
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
            color = Color.White
        )
        Text(
            text = dateText,
            style = MaterialTheme.typography.titleMedium,
            color = CyberCyan
        )

        Spacer(Modifier.height(28.dp))

        Surface(
            color = ObsidianSurface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, ObsidianCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (!isProviderConnected) Icons.Filled.CloudOff else Icons.Filled.Public,
                    contentDescription = null,
                    tint = if (!isProviderConnected) RealmeAmber else ElectricBlueBright,
                    modifier = Modifier.size(34.dp)
                )

                Text(
                    text = when {
                        !isProviderConnected -> "No Remote Provider Connected"
                        device == null -> "No Virtual Phone Selected"
                        device.status == VirtualPhoneState.STARTING -> "${device.name} is Booting..."
                        device.status == VirtualPhoneState.ERROR -> "${device.name} Error"
                        else -> "${device.name} is Offline"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = when {
                        !isProviderConnected -> "Connect a real KVM compute provider in the Phones tab to stream an independent Android OS here. Local device tools work offline without a VPS."
                        device == null -> "Create or select a virtual Android phone in the Phones manager."
                        device.status == VirtualPhoneState.ERROR -> device.errorDetail ?: "Check provider logs and KVM availability."
                        device.status == VirtualPhoneState.STARTING -> "Waiting for real Android display stream from your KVM host."
                        else -> "Start this virtual Android instance to receive its live interactive display stream."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isProviderConnected && device != null && device.status != VirtualPhoneState.ONLINE) {
                        Button(
                            onClick = { onStartDevice(device.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("standby_start_phone_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Start Phone")
                        }
                    } else {
                        Button(
                            onClick = onOpenManager,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("standby_open_manager_button")
                        ) {
                            Text("Connect Provider")
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenTools,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("standby_open_tools_button")
                    ) {
                        Text("Local Tools", color = CyberCyan)
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
private fun LiveRemoteStreamSurface(
    streamUrl: String,
    device: VirtualPhoneRecord,
    onSendInput: (deviceId: String, action: String, x: Int?, y: Int?, x2: Int?, y2: Int?, text: String?, keyCode: String?) -> Unit
) {
    val parts = device.resolution.split("x")
    val devW = parts.getOrNull(0)?.toIntOrNull() ?: 1080
    val devH = parts.getOrNull(1)?.toIntOrNull() ?: 2400

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        return false
                    }
                }

                var downX = 0f
                var downY = 0f
                val detector = GestureDetector(
                    ctx,
                    object : GestureDetector.SimpleOnGestureListener() {
                        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                            val sx = ((e.x / width.coerceAtLeast(1)) * devW).toInt()
                            val sy = ((e.y / height.coerceAtLeast(1)) * devH).toInt()
                            onSendInput(device.id, "tap", sx, sy, null, null, null, null)
                            return true
                        }

                        override fun onLongPress(e: MotionEvent) {
                            val sx = ((e.x / width.coerceAtLeast(1)) * devW).toInt()
                            val sy = ((e.y / height.coerceAtLeast(1)) * devH).toInt()
                            onSendInput(device.id, "long_press", sx, sy, null, null, null, null)
                        }

                        override fun onDoubleTap(e: MotionEvent): Boolean {
                            val sx = ((e.x / width.coerceAtLeast(1)) * devW).toInt()
                            val sy = ((e.y / height.coerceAtLeast(1)) * devH).toInt()
                            onSendInput(device.id, "tap", sx, sy, null, null, null, null)
                            onSendInput(device.id, "tap", sx, sy, null, null, null, null)
                            return true
                        }
                    }
                )

                setOnTouchListener { _, event ->
                    detector.onTouchEvent(event)
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            downX = event.x
                            downY = event.y
                        }
                        MotionEvent.ACTION_UP -> {
                            val dx = event.x - downX
                            val dy = event.y - downY
                            if (kotlin.math.hypot(dx.toDouble(), dy.toDouble()) > 60.0) {
                                val x1 = ((downX / width.coerceAtLeast(1)) * devW).toInt()
                                val y1 = ((downY / height.coerceAtLeast(1)) * devH).toInt()
                                val x2 = ((event.x / width.coerceAtLeast(1)) * devW).toInt()
                                val y2 = ((event.y / height.coerceAtLeast(1)) * devH).toInt()
                                onSendInput(device.id, "swipe", x1, y1, x2, y2, null, null)
                            }
                        }
                    }
                    true
                }

                loadUrl(streamUrl)
            }
        },
        update = { webView ->
            if (webView.url != streamUrl) {
                webView.loadUrl(streamUrl)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun DockShortcut(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("dock_${label.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(24.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = Color.White,
            maxLines = 1
        )
    }
}

private fun currentClock(pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
