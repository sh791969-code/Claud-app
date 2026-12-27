package com.example.local.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.local.data.LocalDeviceProfileEntity
import com.example.local.system.CloudAppLaunchOutcome
import com.example.local.system.CloudPhoneIsolationPolicy
import com.example.local.system.ProfileSandboxFile
import com.example.local.system.ProfileSandboxStorage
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

@Composable
fun NotSupportedIsolationDialog(
    blocked: CloudAppLaunchOutcome.NotSupported,
    canRemoveShortcut: Boolean,
    onRemoveShortcut: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        icon = {
            Icon(
                Icons.Filled.Block,
                contentDescription = "Not Supported",
                tint = RealmeAmber,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "Not Supported in Local Cloud Phone",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${blocked.appName} (${blocked.packageName})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = CyberCyan
                )
                Text(
                    text = blocked.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Isolation active: host Android apps are never opened from Cloud Phone.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                onClick = onDismiss,
                modifier = Modifier.testTag("not_supported_close_button")
            ) {
                Text("Stay in Cloud Phone", color = Color.White)
            }
        },
        dismissButton = {
            if (canRemoveShortcut) {
                TextButton(onClick = onRemoveShortcut) {
                    Text("Remove Icon", color = ErrorRed)
                }
            }
        }
    )
}

@Composable
fun InternalCloudSettingsScreen(
    profile: LocalDeviceProfileEntity,
    storageBytes: Long,
    onUpdateProfile: (LocalDeviceProfileEntity) -> Unit,
    onClearProfileFiles: () -> Unit,
    onBack: () -> Unit
) {
    var nameInput by remember(profile.id, profile.name) { mutableStateOf(profile.name) }
    var brightness by remember(profile.id, profile.brightnessPercent) {
        mutableIntStateOf(CloudPhoneIsolationPolicy.clampBrightness(profile.brightnessPercent))
    }
    var confirmClearFiles by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        InternalTopBar(
            title = "Cloud Phone Settings",
            subtitle = "${profile.name} • Internal Profile Config",
            icon = Icons.Filled.Settings,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlowCard(glowEnabled = true, accent = EmeraldMint) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldMint)
                        Column {
                            Text(
                                text = "Isolated Internal Settings",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "All options below apply only inside this Cloud Phone profile and never open or alter host Android Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                GlowCard(glowEnabled = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Profile Identity", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Profile Device Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onUpdateProfile(profile.copy(name = nameInput.trim().ifBlank { profile.name }))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier.fillMaxWidth().testTag("internal_settings_save_name")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Profile Name", color = Color.White)
                        }
                    }
                }
            }

            item {
                GlowCard(glowEnabled = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Brightness6, contentDescription = null, tint = RealmeAmber)
                            Text("Display & Launcher", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                        Text("Cloud Phone Screen Brightness: $brightness%", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                        Slider(
                            value = brightness.toFloat(),
                            onValueChange = { brightness = it.toInt() },
                            onValueChangeFinished = {
                                onUpdateProfile(profile.copy(brightnessPercent = CloudPhoneIsolationPolicy.clampBrightness(brightness)))
                            },
                            valueRange = 25f..100f,
                            colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = ElectricBlueBright)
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
                                    selected = profile.wallpaperKey == key,
                                    onClick = { onUpdateProfile(profile.copy(wallpaperKey = key)) },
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
                            listOf(4, 5).forEach { col ->
                                FilterChip(
                                    selected = profile.gridColumns == col,
                                    onClick = { onUpdateProfile(profile.copy(gridColumns = col)) },
                                    label = { Text("$col Columns") }
                                )
                            }
                        }
                        InternalSwitchRow("Show Clock Widget", profile.showClockWidget) {
                            onUpdateProfile(profile.copy(showClockWidget = it))
                        }
                        InternalSwitchRow("Show Hardware Widget", profile.showSystemWidget) {
                            onUpdateProfile(profile.copy(showSystemWidget = it))
                        }
                        InternalSwitchRow("Show Bottom Dock", profile.showDock) {
                            onUpdateProfile(profile.copy(showDock = it))
                        }
                    }
                }
            }

            item {
                GlowCard(glowEnabled = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Profile Preferences (Local Only)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(
                            text = "These flags store your Cloud Phone UI state only. Host OS restricts third-party apps from changing real Wi-Fi/Bluetooth/Airplane radios.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        InternalSwitchRow("Wi-Fi Preference Flag", profile.profileWifiTag) {
                            onUpdateProfile(profile.copy(profileWifiTag = it))
                        }
                        InternalSwitchRow("Bluetooth Preference Flag", profile.profileBluetoothTag) {
                            onUpdateProfile(profile.copy(profileBluetoothTag = it))
                        }
                        InternalSwitchRow("Airplane Mode UI Flag", profile.profileAirplaneTag) {
                            onUpdateProfile(profile.copy(profileAirplaneTag = it))
                        }
                        InternalSwitchRow("Profile Sound Effects", profile.soundEnabled) {
                            onUpdateProfile(profile.copy(soundEnabled = it))
                        }
                        InternalSwitchRow("Profile Notifications Shade", profile.notificationsEnabled) {
                            onUpdateProfile(profile.copy(notificationsEnabled = it))
                        }
                        InternalSwitchRow("Battery Saver Dim Mode", profile.batterySaverMode) {
                            onUpdateProfile(
                                profile.copy(
                                    batterySaverMode = it,
                                    brightnessPercent = if (it) 55 else 100
                                )
                            )
                        }
                    }
                }
            }

            item {
                GlowCard(glowEnabled = false) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Isolated Profile Storage", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(
                            text = "Folder: files/profiles/${profile.storageFolderName} • Used: ${formatLocalBytes(storageBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { confirmClearFiles = true },
                                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Clear Files", color = ErrorRed)
                            }
                            OutlinedButton(
                                onClick = { confirmReset = true },
                                border = BorderStroke(1.dp, RealmeAmber.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reset Config", color = RealmeAmber)
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClearFiles) {
        AlertDialog(
            onDismissRequest = { confirmClearFiles = false },
            containerColor = ObsidianSurface,
            title = { Text("Clear '${profile.name}' Files?", color = Color.White) },
            text = { Text("Deletes only the files inside this Cloud Phone profile's isolated folder. Host phone files are untouched.", color = TextSecondary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        onClearProfileFiles()
                        confirmClearFiles = false
                    }
                ) { Text("Clear", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { confirmClearFiles = false }) { Text("Cancel") } }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = ObsidianSurface,
            title = { Text("Reset Profile Settings?", color = Color.White) },
            text = { Text("Restores '${profile.name}' wallpaper, brightness, widgets, and preferences to default.", color = TextSecondary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RealmeAmber),
                    onClick = {
                        onUpdateProfile(
                            profile.copy(
                                wallpaperKey = "cobalt_glass",
                                gridColumns = 4,
                                showClockWidget = true,
                                showSystemWidget = true,
                                showDock = true,
                                brightnessPercent = 100,
                                soundEnabled = true,
                                vibrationEnabled = true,
                                notificationsEnabled = true,
                                batterySaverMode = false,
                                profileWifiTag = true,
                                profileBluetoothTag = false,
                                profileAirplaneTag = false
                            )
                        )
                        confirmReset = false
                    }
                ) { Text("Reset", color = Color.Black) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun InternalProfileFilesScreen(
    profile: LocalDeviceProfileEntity,
    onStorageChanged: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val folderName = profile.storageFolderName.ifBlank { "profile_${profile.id}" }
    var subPath by remember(folderName) { mutableStateOf("") }
    var entries by remember(folderName) { mutableStateOf<List<ProfileSandboxFile>>(emptyList()) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var showNewFolder by remember { mutableStateOf(false) }
    var showNewNote by remember { mutableStateOf(false) }
    var viewingFile by remember { mutableStateOf<Pair<String, String>?>(null) }

    val refresh = {
        entries = ProfileSandboxStorage.list(context, folderName, subPath)
        onStorageChanged()
    }

    LaunchedEffect(folderName, subPath) {
        refresh()
    }

    val importPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val res = ProfileSandboxStorage.importFromUri(context, folderName, subPath, uri)
            statusMsg = res.fold(
                onSuccess = { "Imported '$it' into isolated profile storage." },
                onFailure = { "Import failed: ${it.message}" }
            )
            refresh()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        InternalTopBar(
            title = "Profile Files (Isolated)",
            subtitle = "/${profile.name}${if (subPath.isNotBlank()) "/$subPath" else ""}",
            icon = Icons.Filled.Folder,
            onBack = {
                if (subPath.isNotBlank()) {
                    subPath = subPath.substringBeforeLast('/', "")
                } else {
                    onBack()
                }
            }
        )

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showNewFolder = true }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.CreateNewFolder, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Folder", color = RealmeAmber, maxLines = 1)
                }
                OutlinedButton(onClick = { showNewNote = true }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.NoteAdd, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New File", color = CyberCyan, maxLines = 1)
                }
                OutlinedButton(onClick = { importPicker.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Import", color = EmeraldMint, maxLines = 1)
                }
            }
            if (!statusMsg.isNullOrBlank()) {
                Text(statusMsg!!, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (entries.isEmpty()) {
                item {
                    GlowCard(glowEnabled = false) {
                        Text(
                            text = "This profile's isolated folder is empty. Files created or imported here stay strictly separate from other profiles.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(entries, key = { it.relativePath }) { entry ->
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (entry.isDirectory) {
                                    subPath = entry.relativePath
                                } else {
                                    val txt = ProfileSandboxStorage.readTextFile(context, folderName, entry.relativePath)
                                    viewingFile = entry.name to (txt ?: "Binary file (${formatLocalBytes(entry.sizeBytes)}). Stored safely inside this profile.")
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (entry.isDirectory) Icons.Filled.Folder else Icons.Filled.Description,
                                contentDescription = null,
                                tint = if (entry.isDirectory) RealmeAmber else CyberCyan
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.name, color = Color.White, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(if (entry.isDirectory) "Folder" else formatLocalBytes(entry.sizeBytes), color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = {
                                ProfileSandboxStorage.delete(context, folderName, entry.relativePath)
                                refresh()
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolder) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolder = false },
            containerColor = ObsidianSurface,
            title = { Text("New Profile Folder", color = Color.White) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Folder name") }, singleLine = true) },
            confirmButton = {
                Button(onClick = {
                    ProfileSandboxStorage.createFolder(context, folderName, subPath, name)
                    showNewFolder = false
                    refresh()
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewFolder = false }) { Text("Cancel") } }
        )
    }

    if (showNewNote) {
        var name by remember { mutableStateOf("note.txt") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewNote = false },
            containerColor = ObsidianSurface,
            title = { Text("New Profile File", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("File name") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Content") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    ProfileSandboxStorage.writeTextFile(context, folderName, subPath, name, body)
                    showNewNote = false
                    refresh()
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNewNote = false }) { Text("Cancel") } }
        )
    }

    viewingFile?.let { (fname, fcontent) ->
        AlertDialog(
            onDismissRequest = { viewingFile = null },
            containerColor = ObsidianSurface,
            title = { Text(fname, color = Color.White) },
            text = { Text(fcontent, color = TextSecondary, style = MaterialTheme.typography.bodySmall) },
            confirmButton = { TextButton(onClick = { viewingFile = null }) { Text("Close", color = CyberCyan) } }
        )
    }
}

@Composable
fun InternalNotesAppScreen(
    profile: LocalDeviceProfileEntity,
    onSaveNotes: (String) -> Unit,
    onBack: () -> Unit
) {
    var text by remember(profile.id, profile.profileNotes) { mutableStateOf(profile.profileNotes) }
    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        InternalTopBar(
            title = "Notes",
            subtitle = "Private to ${profile.name}",
            icon = Icons.Filled.Description,
            onBack = onBack
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Profile Notes (stored offline)") },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                onClick = { onSaveNotes(text) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Save to Profile", color = Color.White)
            }
        }
    }
}

@Composable
fun InternalCalculatorAppScreen(
    profileName: String,
    onBack: () -> Unit
) {
    var expr by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var storedValue by remember { mutableStateOf<Double?>(null) }

    val applyDigit: (String) -> Unit = { d ->
        expr = if (expr == "0" && d != ".") d else expr + d
        display = expr.ifBlank { "0" }
    }
    val compute: (Double, Double, String) -> Double = { a, b, op ->
        when (op) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> if (b != 0.0) a / b else Double.NaN
            else -> b
        }
    }
    val pressOp: (String) -> Unit = { op ->
        val current = expr.toDoubleOrNull() ?: display.toDoubleOrNull() ?: 0.0
        storedValue = if (storedValue != null && pendingOp != null && expr.isNotBlank()) {
            compute(storedValue!!, current, pendingOp!!)
        } else {
            current
        }
        pendingOp = op
        expr = ""
        display = storedValue?.let { if (it.isNaN()) "Error" else if (it % 1.0 == 0.0) it.toLong().toString() else "%.4f".format(it).trimEnd('0').trimEnd('.') } ?: "0"
    }

    val rows = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", ".", "+")
    )

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        InternalTopBar(
            title = "Calculator",
            subtitle = "$profileName • Internal App",
            icon = Icons.Filled.Calculate,
            onBack = onBack
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianCardBorder),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.BottomEnd) {
                    Column(horizontalAlignment = Alignment.End) {
                        if (pendingOp != null) {
                            Text("${storedValue ?: ""} $pendingOp", color = CyberCyan, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(display, color = Color.White, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    }
                }
            }
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+")
                        val isClear = key == "C"
                        Button(
                            onClick = {
                                when {
                                    isClear -> { expr = ""; display = "0"; storedValue = null; pendingOp = null }
                                    isOp -> pressOp(key)
                                    else -> applyDigit(key)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isClear -> ErrorRed.copy(alpha = 0.25f)
                                    isOp -> ElectricBlue.copy(alpha = 0.35f)
                                    else -> ObsidianSurfaceVariant
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(62.dp)
                        ) {
                            Text(key, color = if (isClear) ErrorRed else Color.White, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val cur = expr.toDoubleOrNull() ?: 0.0
                    if (storedValue != null && pendingOp != null) {
                        val res = compute(storedValue!!, cur, pendingOp!!)
                        display = if (res.isNaN()) "Error" else if (res % 1.0 == 0.0) res.toLong().toString() else "%.4f".format(res).trimEnd('0').trimEnd('.')
                        expr = if (res.isNaN()) "" else display
                        storedValue = null
                        pendingOp = null
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("=", color = Color.White, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun InternalTopBar(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianSurface)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("internal_app_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Icon(icon, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Text(subtitle, color = CyberCyan, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InternalSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
