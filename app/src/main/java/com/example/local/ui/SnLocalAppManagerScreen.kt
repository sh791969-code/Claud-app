package com.example.local.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.local.SnLocalUiState
import com.example.local.data.PinnedLocalAppEntity
import com.example.local.system.LocalAppItem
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

@Composable
fun SnLocalAppManagerScreen(
    state: SnLocalUiState,
    showSystemApps: Boolean,
    pinnedApps: List<PinnedLocalAppEntity>,
    onToggleSystemApps: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onLaunch: (LocalAppItem) -> Unit,
    onOpenPermissions: (LocalAppItem) -> Unit,
    onTogglePin: (LocalAppItem, Boolean) -> Unit,
    onAddToProfile: (LocalAppItem, Int, String?) -> Unit = { _, _, _ -> },
    onUninstall: (LocalAppItem) -> Unit,
    onInstallApk: (Uri) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var confirmUninstall by remember { mutableStateOf<LocalAppItem?>(null) }
    var addShortcutApp by remember { mutableStateOf<LocalAppItem?>(null) }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onInstallApk(uri) }

    val pinnedSet = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    val filtered = remember(state.installedApps, search) {
        state.installedApps.filter {
            search.isBlank() ||
                it.label.contains(search, ignoreCase = true) ||
                it.packageName.contains(search, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "App Manager (${filtered.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh installed apps", tint = ElectricBlueBright)
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search installed apps") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = showSystemApps, onCheckedChange = onToggleSystemApps)
                    Text("System apps", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Button(
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Android, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Install APK", color = Color.White)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                val isPinned = pinnedSet.contains(app.packageName)
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppDrawableIcon(drawable = app.icon, fallbackLabel = app.label, size = 44.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(app.packageName)
                                        if (app.versionName.isNotBlank()) append(" • v${app.versionName}")
                                        if (app.apkSizeBytes > 0L) append(" • APK ${formatLocalBytes(app.apkSizeBytes)}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { addShortcutApp = app }) {
                                Icon(
                                    imageVector = Icons.Filled.AddToHomeScreen,
                                    contentDescription = "Add to profile home",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { onTogglePin(app, isPinned) }) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = if (isPinned) "Unpin" else "Pin",
                                    tint = if (isPinned) RealmeAmber else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { onLaunch(app) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                            }
                            OutlinedButton(
                                onClick = { onOpenPermissions(app) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Permissions", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
                            }
                            if (!app.isSystem) {
                                IconButton(onClick = { confirmUninstall = app }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Uninstall", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    addShortcutApp?.let { app ->
        var pageIndex by remember { mutableIntStateOf(0) }
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addShortcutApp = null },
            containerColor = ObsidianSurface,
            title = { Text("Add ${app.label} to Profile", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = pageIndex == 0,
                            onClick = { pageIndex = 0 },
                            label = { Text("Page 1") }
                        )
                        FilterChip(
                            selected = pageIndex == 1,
                            onClick = { pageIndex = 1 },
                            label = { Text("Page 2") }
                        )
                    }
                    OutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        label = { Text("Folder name (optional)") },
                        placeholder = { Text("e.g. Social, Tools, Games") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    onClick = {
                        onAddToProfile(app, pageIndex, folderName.ifBlank { null })
                        addShortcutApp = null
                    }
                ) { Text("Add", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { addShortcutApp = null }) { Text("Cancel") } }
        )
    }

    confirmUninstall?.let { app ->
        AlertDialog(
            onDismissRequest = { confirmUninstall = null },
            containerColor = ObsidianSurface,
            title = { Text("Uninstall ${app.label}?", color = Color.White) },
            text = { Text("Android will show the official uninstall confirmation dialog for ${app.packageName}.", color = TextSecondary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        onUninstall(app)
                        confirmUninstall = null
                    }
                ) { Text("Continue", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { confirmUninstall = null }) { Text("Cancel") } }
        )
    }
}
