package com.example.sncloud.ui

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.sncloud.RemoteInputPayload
import com.example.sncloud.SnUiState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SnRemoteViewerScreen(
    state: SnUiState,
    onStartStream: () -> Unit,
    onRefreshStream: () -> Unit,
    onSendInput: (RemoteInputPayload) -> Unit,
    onRotate: (String) -> Unit,
    onScreenshot: () -> Unit,
    onToggleFullscreen: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val stream = state.streamSession
    val deviceInfo = state.deviceInfo
    var surfaceSize by remember { mutableStateOf(IntSize(1080, 2400)) }
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var showKeyboardDialog by remember { mutableStateOf(false) }
    var textToSend by remember { mutableStateOf("") }
    var isLandscape by remember { mutableStateOf(false) }

    val targetResolution = remember(deviceInfo?.resolution, isLandscape) {
        val parts = deviceInfo?.resolution?.split("x")
        val w = parts?.getOrNull(0)?.toIntOrNull() ?: 1080
        val h = parts?.getOrNull(1)?.toIntOrNull() ?: 2400
        if (isLandscape) h to w else w to h
    }

    fun mapPoint(offset: Offset): Pair<Int, Int> {
        val sw = surfaceSize.width.coerceAtLeast(1)
        val sh = surfaceSize.height.coerceAtLeast(1)
        val rx = ((offset.x / sw) * targetResolution.first).toInt().coerceIn(0, targetResolution.first)
        val ry = ((offset.y / sh) * targetResolution.second).toInt().coerceIn(0, targetResolution.second)
        return rx to ry
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        if (!state.isRemoteFullscreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Remote Viewer",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = if (stream?.active == true) "WebRTC • Connected" else "Streaming Disconnected",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (stream?.active == true) CyberCyan else TextSecondary
                    )
                }
                IconButton(onClick = onRefreshStream) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh stream", tint = ElectricBlueBright)
                }
                IconButton(onClick = { onToggleFullscreen(true) }) {
                    Icon(Icons.Filled.Fullscreen, contentDescription = "Full-screen mode", tint = Color.White)
                }
            }
        }

        // Live WebRTC Viewport (never displays fake static phone images!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { surfaceSize = it }
                .pointerInput(stream?.active, targetResolution) {
                    if (stream?.active == true) {
                        detectTapGestures(
                            onTap = { pt ->
                                val (x, y) = mapPoint(pt)
                                onSendInput(RemoteInputPayload(action = "tap", x = x, y = y))
                            },
                            onDoubleTap = { pt ->
                                val (x, y) = mapPoint(pt)
                                onSendInput(RemoteInputPayload(action = "double_tap", x = x, y = y))
                            },
                            onLongPress = { pt ->
                                val (x, y) = mapPoint(pt)
                                onSendInput(RemoteInputPayload(action = "long_press", x = x, y = y, durationMs = 700))
                            }
                        )
                    }
                }
                .pointerInput(stream?.active, targetResolution) {
                    if (stream?.active == true) {
                        detectDragGestures(
                            onDragStart = { start -> dragStart = start },
                            onDragEnd = { dragStart = null },
                            onDragCancel = { dragStart = null },
                            onDrag = { change, _ ->
                                val start = dragStart
                                if (start != null) {
                                    val delta = change.position - start
                                    if (delta.getDistance() > 60f) {
                                        val (x1, y1) = mapPoint(start)
                                        val (x2, y2) = mapPoint(change.position)
                                        onSendInput(
                                            RemoteInputPayload(
                                                action = "swipe",
                                                x = x1,
                                                y = y1,
                                                x2 = x2,
                                                y2 = y2,
                                                durationMs = 260
                                            )
                                        )
                                        dragStart = change.position
                                    }
                                }
                            }
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val streamUrl = stream?.streamUrl
            val isSafeStreamUrl = !streamUrl.isNullOrBlank() &&
                (streamUrl.startsWith("https://") || streamUrl.startsWith("http://"))

            if (stream?.active == true && isSafeStreamUrl) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    return !(url.startsWith("https://") || url.startsWith("http://"))
                                }
                            }
                            loadUrl(streamUrl!!)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ObsidianCardBorder),
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideocamOff,
                            contentDescription = "Stream disconnected",
                            tint = TextSecondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Live Screen Stream Inactive",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = stream?.error
                                ?: "Start the Android 14 emulator on your KVM VPS and configure the WebRTC signaling URL in the backend to stream the live screen here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onStartStream,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("sn_start_stream_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start WebRTC Session", color = Color.White)
                        }
                    }
                }
            }

            if (state.isRemoteFullscreen) {
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    IconButton(onClick = { onToggleFullscreen(false) }) {
                        Icon(Icons.Filled.FullscreenExit, contentDescription = "Exit full-screen", tint = Color.White)
                    }
                }
            }
        }

        // Hardware Navigation & Control Bar
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSendInput(RemoteInputPayload(action = "keyevent", keyCode = "BACK")) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                IconButton(onClick = { onSendInput(RemoteInputPayload(action = "keyevent", keyCode = "HOME")) }) {
                    Icon(Icons.Filled.Home, contentDescription = "Home", tint = Color.White)
                }
                IconButton(onClick = { onSendInput(RemoteInputPayload(action = "keyevent", keyCode = "RECENTS")) }) {
                    Icon(Icons.Filled.ViewAgenda, contentDescription = "Recent Apps", tint = Color.White)
                }
                IconButton(onClick = { showKeyboardDialog = true }) {
                    Icon(Icons.Filled.Keyboard, contentDescription = "Keyboard Input", tint = CyberCyan)
                }
                IconButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                        if (clipText.isNotBlank()) {
                            onSendInput(RemoteInputPayload(action = "text", text = clipText))
                        }
                    }
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = "Paste Clipboard", tint = ElectricBlueBright)
                }
                IconButton(
                    onClick = {
                        isLandscape = !isLandscape
                        onRotate(if (isLandscape) "landscape" else "portrait")
                    }
                ) {
                    Icon(Icons.Filled.ScreenRotation, contentDescription = "Rotate Screen", tint = Color.White)
                }
                IconButton(onClick = onScreenshot) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Screenshot", tint = Color.White)
                }
            }
        }
    }

    if (showKeyboardDialog) {
        AlertDialog(
            onDismissRequest = { showKeyboardDialog = false },
            title = { Text("Send Keyboard Input") },
            text = {
                OutlinedTextField(
                    value = textToSend,
                    onValueChange = { textToSend = it },
                    label = { Text("Text to type on Android 14") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (textToSend.isNotBlank()) {
                            onSendInput(RemoteInputPayload(action = "text", text = textToSend))
                        }
                        textToSend = ""
                        showKeyboardDialog = false
                    }
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeyboardDialog = false }) { Text("Cancel") }
            }
        )
    }
}
