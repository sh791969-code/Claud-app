package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.InstalledVirtualAppEntity
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CoralRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.TextSecondary
import com.example.util.HostAppTransferHelper
import com.example.util.InstalledHostApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HostAppIcon(
    hostApp: InstalledHostApp?,
    fallbackLabel: String,
    fallbackColor: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val iconBitmap = remember(hostApp?.packageName, hostApp?.icon) {
        HostAppTransferHelper.drawableToImageBitmap(hostApp?.icon)
    }
    if (iconBitmap != null) {
        Image(
            bitmap = iconBitmap,
            contentDescription = hostApp?.label ?: fallbackLabel,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.5.dp, fallbackColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = fallbackLabel.take(2).uppercase(),
                color = fallbackColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.34f).sp
            )
        }
    }
}

@Composable
fun VirtualClockApp(
    brand: DeviceBrand,
    isCompactMini: Boolean
) {
    var nowText by remember { mutableStateOf("00:00:00") }
    var dateText by remember { mutableStateOf("") }
    var stopwatchRunning by remember { mutableStateOf(false) }
    var stopwatchMs by remember { mutableLongStateOf(0L) }
    var timerSecondsLeft by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        while (true) {
            val d = Date()
            nowText = timeFmt.format(d)
            dateText = dateFmt.format(d)
            delay(1000L)
        }
    }

    LaunchedEffect(stopwatchRunning) {
        while (stopwatchRunning) {
            delay(100L)
            stopwatchMs += 100L
        }
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSecondsLeft > 0) {
            delay(1000L)
            timerSecondsLeft -= 1
            if (timerSecondsLeft == 0) timerRunning = false
        }
    }

    val swSec = (stopwatchMs / 1000) % 60
    val swMin = (stopwatchMs / 60000) % 60
    val swDec = (stopwatchMs % 1000) / 100

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D18))
            .padding(if (isCompactMini) 8.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompactMini) 8.dp else 14.dp)
    ) {
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (isCompactMini) 10.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = nowText,
                        style = if (isCompactMini) MaterialTheme.typography.titleLarge else MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = brand.accentColor
                    )
                }
            }
        }

        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Stopwatch", style = MaterialTheme.typography.titleSmall, color = SkyAzure, fontWeight = FontWeight.Bold)
                    Text(
                        text = "%02d:%02d.%d".format(swMin, swSec, swDec),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { stopwatchRunning = !stopwatchRunning },
                            colors = ButtonDefaults.buttonColors(containerColor = if (stopwatchRunning) RealmeAmber else InfinixGreen)
                        ) {
                            Icon(
                                imageVector = if (stopwatchRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = ObsidianBg,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (stopwatchRunning) "Pause" else "Start", color = ObsidianBg, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = {
                            stopwatchRunning = false
                            stopwatchMs = 0L
                        }) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Timer", style = MaterialTheme.typography.titleSmall, color = AuroraPurple, fontWeight = FontWeight.Bold)
                    Text(
                        text = "%02d:%02d".format(timerSecondsLeft / 60, timerSecondsLeft % 60),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30 to "30s", 60 to "1m", 300 to "5m").forEach { (sec, label) ->
                            Surface(
                                color = ObsidianSurfaceVariant,
                                shape = CircleShape,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        timerRunning = false
                                        timerSecondsLeft = sec
                                    }
                            ) {
                                Text(
                                    text = label,
                                    color = CyberCyan,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (timerSecondsLeft == 0) timerSecondsLeft = 60
                            timerRunning = !timerRunning
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (timerRunning) CoralRose else CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (timerRunning) "Stop Timer" else "Start Timer", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualCalendarApp(
    brand: DeviceBrand,
    isCompactMini: Boolean
) {
    val calendar = remember { Calendar.getInstance() }
    val today = remember { calendar.get(Calendar.DAY_OF_MONTH) }
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time) }
    val daysInMonth = remember { calendar.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstDayOffset = remember {
        val c = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
        c.get(Calendar.DAY_OF_WEEK) - 1
    }
    val headers = listOf("S", "M", "T", "W", "T", "F", "S")
    val cells = remember(daysInMonth, firstDayOffset) {
        buildList<Int?> {
            repeat(firstDayOffset) { add(null) }
            for (d in 1..daysInMonth) add(d)
            while (size % 7 != 0) add(null)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D18))
            .padding(if (isCompactMini) 8.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = brand.accentColor)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, brand.accentColor.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    headers.forEach { h ->
                        Text(
                            text = h,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        week.forEach { day ->
                            val isToday = day == today
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isCompactMini) 28.dp else 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isCompactMini) 24.dp else 34.dp)
                                            .clip(CircleShape)
                                            .background(if (isToday) brand.accentColor else Color.Transparent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            color = if (isToday) ObsidianBg else Color.White,
                                            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Normal,
                                            style = MaterialTheme.typography.bodySmall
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
}

@Composable
fun VirtualFilesApp(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    installedApps: List<InstalledVirtualAppEntity>,
    hostAppMap: Map<String, InstalledHostApp>,
    notesFlow: Flow<List<CloudNoteEntity>>,
    isCompactMini: Boolean,
    onOpenNotes: () -> Unit,
    onOpenApp: (InstalledVirtualAppEntity) -> Unit
) {
    val notes by notesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val usedGb = ((installedApps.size * 0.12f) + (notes.size * 0.02f) + 6.4f).coerceAtMost(phone.storageGb.toFloat())
    val usedRatio = (usedGb / phone.storageGb.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D18)),
        contentPadding = PaddingValues(if (isCompactMini) 8.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Storage, contentDescription = null, tint = CyberCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cloud Storage (${"%.1f".format(usedGb)} / ${phone.storageGb} GB)",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { usedRatio },
                        color = brand.accentColor,
                        trackColor = ObsidianBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenNotes)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = RealmeAmber)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Documents & Notes", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("${notes.size} saved files inside ${phone.name}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Folder, contentDescription = null, tint = InfinixGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Cloud App Data (${installedApps.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = InfinixGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(installedApps, key = { "file_app_${it.id}" }) { app ->
            val hostMatch = HostAppTransferHelper.extractPackageName(app.appKey)?.let { hostAppMap[it] }
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenApp(app) }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HostAppIcon(
                        hostApp = hostMatch,
                        fallbackLabel = app.name,
                        fallbackColor = Color(app.badgeColorHex),
                        size = 34.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.name, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (hostMatch != null) "Transferred • Isolated" else app.category,
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualSandboxApp(
    phone: CloudPhoneEntity,
    brand: DeviceBrand,
    installedApps: List<InstalledVirtualAppEntity>,
    hostAppMap: Map<String, InstalledHostApp>,
    isCompactMini: Boolean,
    onOpenInCloudBrowser: (String) -> Unit,
    onBackHome: () -> Unit
) {
    val pkg = remember(phone.browserUrl) {
        phone.browserUrl.removePrefix(HostAppTransferHelper.SANDBOX_URL_PREFIX)
    }
    val hostApp = hostAppMap[pkg]
    val installedMatch = installedApps.firstOrNull {
        it.appKey == HostAppTransferHelper.appKeyForHost(pkg)
    }
    val appName = hostApp?.label ?: installedMatch?.name ?: pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    val appColor = installedMatch?.let { Color(it.badgeColorHex) } ?: brand.accentColor

    var isolateStorage by remember(phone.id, pkg) { mutableStateOf(true) }
    var blockExternalLinks by remember(phone.id, pkg) { mutableStateOf(true) }
    var cacheNotice by remember(phone.id, pkg) { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080C17)),
        contentPadding = PaddingValues(if (isCompactMini) 10.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(if (isCompactMini) 6.dp else 18.dp))
            HostAppIcon(
                hostApp = hostApp,
                fallbackLabel = appName,
                fallbackColor = appColor,
                size = if (isCompactMini) 56.dp else 88.dp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = appName,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = pkg,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        item {
            Surface(
                color = InfinixGreen.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = InfinixGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Running inside ${phone.name} container — does NOT open or connect to your real phone app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }

        item {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Container Isolation", color = CyberCyan, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Separate Cloud Storage", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isolateStorage, onCheckedChange = { isolateStorage = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Block Host App Redirects", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = blockExternalLinks, onCheckedChange = { blockExternalLinks = it })
                    }
                    OutlinedButton(
                        onClick = { cacheNotice = "Cleared isolated cache for $appName inside ${phone.name}" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Clear Container Cache", color = RealmeAmber)
                    }
                    if (cacheNotice != null) {
                        Text(cacheNotice!!, color = InfinixGreen, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val encoded = URLEncoder.encode("$appName web app", "UTF-8")
                    onOpenInCloudBrowser("https://www.google.com/search?q=$encoded")
                },
                colors = ButtonDefaults.buttonColors(containerColor = brand.accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open $appName Web Inside Cloud", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("Back to Cloud Home", color = Color.White)
            }
        }
    }
}
