package com.example.local.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.local.data.LocalDeviceProfileEntity
import com.example.local.system.VirtualizationCompatibilityReport
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.TextSecondary

val PROFILE_WALLPAPERS = listOf(
    "cobalt_glass" to "Cobalt Glass",
    "aurora_blue" to "Aurora Blue",
    "midnight_navy" to "Midnight Navy",
    "cyber_grid" to "Cyber Grid"
)

@Composable
fun ProfileWallpaperBackground(
    wallpaperKey: String,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (wallpaperKey) {
        "cobalt_glass" -> R.drawable.img_wall_cobalt_glass_1798389107947
        "aurora_blue" -> R.drawable.img_wall_aurora_blue_1798389107213
        else -> null
    }
    if (drawableRes != null) {
        val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
        AsyncImage(
            model = drawableRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val brush = when (wallpaperKey) {
            "midnight_navy" -> Brush.verticalGradient(
                listOf(Color(0xFF030712), Color(0xFF0A1D4D), Color(0xFF050B18))
            )
            else -> Brush.verticalGradient(
                listOf(Color(0xFF06101F), Color(0xFF0C2E59), Color(0xFF040914))
            )
        }
        Box(modifier = modifier.background(brush))
    }
}

@Composable
fun SnLocalProfilesScreen(
    profiles: List<LocalDeviceProfileEntity>,
    activeProfileId: Long?,
    storageSizes: Map<Long, Long>,
    shortcutCounts: Map<Long, Int>,
    virtReport: VirtualizationCompatibilityReport?,
    glowEnabled: Boolean,
    onRefreshVirt: () -> Unit,
    onSelectAndOpen: (Long) -> Unit,
    onCreateProfile: (name: String, wallpaperKey: String, gridColumns: Int) -> Unit,
    onUpdateProfile: (LocalDeviceProfileEntity) -> Unit,
    onDeleteProfile: (LocalDeviceProfileEntity) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<LocalDeviceProfileEntity?>(null) }
    var deletingProfile by remember { mutableStateOf<LocalDeviceProfileEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Local Phone Profiles",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Offline launcher profiles • Zero VPS needed",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
                Button(
                    onClick = { showCreate = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_profile_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New", color = Color.White)
                }
            }
        }

        // Honest Android 14 Virtualization Compatibility Card
        item {
            GlowCard(
                glowEnabled = glowEnabled,
                accent = if (virtReport?.localEngineReady == true) EmeraldMint else RealmeAmber
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.ViewInAr,
                                contentDescription = null,
                                tint = if (virtReport?.localEngineReady == true) EmeraldMint else RealmeAmber
                            )
                            Text(
                                text = "Android 14 Virtual Device Status",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        IconButton(onClick = onRefreshVirt) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Re-check virtualization", tint = CyberCyan, modifier = Modifier.size(18.dp))
                        }
                    }

                    LocalPillBadge(
                        text = virtReport?.statusHeadline ?: "CHECKING HOST...",
                        color = if (virtReport?.localEngineReady == true) EmeraldMint else RealmeAmber
                    )

                    Text(
                        text = virtReport?.honestExplanation
                            ?: "Inspecting local host hardware virtualization capabilities...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    if (virtReport != null) {
                        Text(
                            text = "Host: ${virtReport.hostModel} • Android ${virtReport.hostAndroidVersion} • ${virtReport.primaryAbi}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Local Profiles (${profiles.size}) — run on host OS with separate SN storage",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        items(profiles, key = { it.id }) { profile ->
            val isActive = profile.id == activeProfileId
            val usedBytes = storageSizes[profile.id] ?: 0L
            val shortcutCount = shortcutCounts[profile.id] ?: 0

            GlowCard(glowEnabled = isActive, accent = if (isActive) CyberCyan else ElectricBlueBright) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectAndOpen(profile.id) }
                    ) {
                        ProfileWallpaperBackground(
                            wallpaperKey = profile.wallpaperKey,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isActive) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Active profile",
                                tint = EmeraldMint,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            LocalPillBadge(
                                text = if (isActive) "ACTIVE" else "LOCAL PROFILE",
                                color = if (isActive) EmeraldMint else CyberCyan
                            )
                        }

                        Text(
                            text = "${PROFILE_WALLPAPERS.firstOrNull { it.first == profile.wallpaperKey }?.second ?: "Cobalt Glass"} • ${profile.gridColumns}-col grid • $shortcutCount shortcuts",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.FolderSpecial, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Isolated SN Storage: ${formatLocalBytes(usedBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onSelectAndOpen(profile.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.OpenInFull, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Launch", maxLines = 1)
                            }
                            IconButton(onClick = { editingProfile = profile }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Customize profile", tint = CyberCyan, modifier = Modifier.size(18.dp))
                            }
                            if (!profile.isDefault) {
                                IconButton(onClick = { deletingProfile = profile }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete profile", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        ProfileEditorDialog(
            title = "New Local Profile",
            initialName = "Work Profile",
            initialWallpaper = "aurora_blue",
            initialColumns = 4,
            initialClock = true,
            initialSysWidget = true,
            showWidgetToggles = false,
            onDismiss = { showCreate = false },
            onSave = { name, wall, cols, _, _ ->
                onCreateProfile(name, wall, cols)
                showCreate = false
            }
        )
    }

    editingProfile?.let { target ->
        ProfileEditorDialog(
            title = "Customize ${target.name}",
            initialName = target.name,
            initialWallpaper = target.wallpaperKey,
            initialColumns = target.gridColumns,
            initialClock = target.showClockWidget,
            initialSysWidget = target.showSystemWidget,
            showWidgetToggles = true,
            onDismiss = { editingProfile = null },
            onSave = { name, wall, cols, clock, sys ->
                onUpdateProfile(
                    target.copy(
                        name = name,
                        wallpaperKey = wall,
                        gridColumns = cols,
                        showClockWidget = clock,
                        showSystemWidget = sys
                    )
                )
                editingProfile = null
            }
        )
    }

    deletingProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProfile = null },
            containerColor = ObsidianSurface,
            title = { Text("Delete '${target.name}'?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Removes this local launcher profile, its shortcuts, and its isolated SN storage directory. Your real Android apps stay untouched.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        onDeleteProfile(target)
                        deletingProfile = null
                    }
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { deletingProfile = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ProfileEditorDialog(
    title: String,
    initialName: String,
    initialWallpaper: String,
    initialColumns: Int,
    initialClock: Boolean,
    initialSysWidget: Boolean,
    showWidgetToggles: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, wallpaper: String, columns: Int, showClock: Boolean, showSys: Boolean) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var wallpaper by remember(initialWallpaper) { mutableStateOf(initialWallpaper) }
    var cols by remember(initialColumns) { mutableIntStateOf(initialColumns) }
    var clock by remember(initialClock) { mutableStateOf(initialClock) }
    var sys by remember(initialSysWidget) { mutableStateOf(initialSysWidget) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Wallpaper", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PROFILE_WALLPAPERS.forEach { (key, label) ->
                        FilterChip(
                            selected = wallpaper == key,
                            onClick = { wallpaper = key },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.28f),
                                selectedLabelColor = CyberCyan
                            )
                        )
                    }
                }
                Text("Home Grid Columns", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 5).forEach { count ->
                        FilterChip(
                            selected = cols == count,
                            onClick = { cols = count },
                            label = { Text("$count Columns") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.28f),
                                selectedLabelColor = CyberCyan
                            )
                        )
                    }
                }
                if (showWidgetToggles) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Clock Widget", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        Switch(checked = clock, onCheckedChange = { clock = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Live Hardware Widget", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        Switch(checked = sys, onCheckedChange = { sys = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                onClick = { onSave(name.trim().ifBlank { "Local Profile" }, wallpaper, cols, clock, sys) }
            ) { Text("Save", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
