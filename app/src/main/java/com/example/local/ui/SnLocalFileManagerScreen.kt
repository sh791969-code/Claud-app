package com.example.local.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.local.data.SavedSafFolderEntity
import com.example.local.system.SafFileCategory
import com.example.local.system.SafFileEntry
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
fun SnLocalFileManagerScreen(
    state: SnLocalUiState,
    savedFolders: List<SavedSafFolderEntity>,
    glowEnabled: Boolean,
    onFolderPicked: (Uri) -> Unit,
    onOpenSavedFolder: (SavedSafFolderEntity) -> Unit,
    onRemoveSavedFolder: (SavedSafFolderEntity) -> Unit,
    onOpenSubfolder: (SafFileEntry) -> Unit,
    onNavigateUp: () -> Unit,
    onRefresh: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onStageClipboard: (SafFileEntry, Boolean) -> Unit,
    onClearClipboard: () -> Unit,
    onPasteHere: () -> Unit,
    onRenameEntry: (SafFileEntry, String) -> Unit,
    onDeleteEntry: (SafFileEntry) -> Unit,
    onShareFile: (SafFileEntry) -> Unit,
    onOpenFile: (SafFileEntry) -> Unit,
    onInstallApkPicker: (Uri) -> Unit
) {
    var showNewFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<SafFileEntry?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<SafFileEntry?>(null) }
    var activeCategory by remember { mutableStateOf(SafFileCategory.ALL) }

    val treePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) onFolderPicked(uri) }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onInstallApkPicker(uri) }

    val filteredEntries = remember(state.safEntries, activeCategory) {
        state.safEntries.filter { activeCategory.matches(it) }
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (state.activeTreeUri != null) {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up", tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "File Manager (SAF)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (state.activeTreeUri != null) {
                                state.safStack.joinToString(" / ") { it.label }
                            } else {
                                "Downloads, Docs, Images, Videos & APKs"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (state.activeTreeUri != null) {
                    IconButton(onClick = { showNewFolder = true }) {
                        Icon(Icons.Filled.CreateNewFolder, contentDescription = "New folder", tint = RealmeAmber)
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = ElectricBlueBright)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { treePicker.launch(null) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Folder", color = Color.White, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                    border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Android, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Install APK", color = EmeraldMint, maxLines = 1)
                }
            }

            state.fileClipboard?.let { clip ->
                Surface(
                    color = ElectricBlue.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (clip.isMove) Icons.AutoMirrored.Filled.DriveFileMove else Icons.Filled.ContentCopy,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${if (clip.isMove) "Move" else "Copy"}: ${clip.entry.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.activeTreeUri != null) {
                            TextButton(onClick = onPasteHere) {
                                Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Paste", color = EmeraldMint)
                            }
                        }
                        IconButton(onClick = onClearClipboard) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (state.activeTreeUri != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SafFileCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = activeCategory == cat,
                            onClick = { activeCategory = cat },
                            label = { Text(cat.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.25f),
                                selectedLabelColor = CyberCyan,
                                containerColor = ObsidianSurfaceVariant,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = activeCategory == cat,
                                borderColor = ObsidianCardBorder,
                                selectedBorderColor = CyberCyan
                            )
                        )
                    }
                }
            }
        }

        if (state.activeTreeUri == null) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (savedFolders.isEmpty()) {
                    item {
                        GlowCard(glowEnabled = glowEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Privacy-First Local Storage Access",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Tap Add Folder to pick Internal Storage folders (Downloads, Documents, DCIM, Pictures, Movies) using Android Storage Access Framework. Copy, Move, Rename, Delete, Share, and APK install all work offline without broad storage permissions.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(savedFolders, key = { it.uriString }) { folder ->
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ObsidianCardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSavedFolder(folder) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Folder, contentDescription = null, tint = RealmeAmber, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(folder.displayName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                    Text("Saved shortcut • ${formatTimestamp(folder.addedAtMs)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                IconButton(onClick = { onRemoveSavedFolder(folder) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove shortcut", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredEntries, key = { it.documentId }) { entry ->
                    val isApk = !entry.isDirectory && entry.name.endsWith(".apk", ignoreCase = true)
                    val isImg = SafFileCategory.IMAGES.matches(entry)
                    val isVid = SafFileCategory.VIDEOS.matches(entry)
                    val isDoc = SafFileCategory.DOCUMENTS.matches(entry)
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (entry.isDirectory) onOpenSubfolder(entry) else onOpenFile(entry)
                            }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when {
                                        entry.isDirectory -> Icons.Filled.Folder
                                        isApk -> Icons.Filled.Android
                                        isImg -> Icons.Filled.Image
                                        isVid -> Icons.Filled.Movie
                                        isDoc -> Icons.Filled.Description
                                        else -> Icons.Filled.InsertDriveFile
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        entry.isDirectory -> RealmeAmber
                                        isApk -> EmeraldMint
                                        isImg -> CyberCyan
                                        isVid -> Color(0xFF93C5FD)
                                        else -> ElectricBlueBright
                                    },
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.name, style = MaterialTheme.typography.bodyMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = if (entry.isDirectory) "Folder" else formatLocalBytes(entry.sizeBytes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (!entry.isDirectory) {
                                    IconButton(onClick = { onStageClipboard(entry, false) }) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = CyberCyan, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onStageClipboard(entry, true) }) {
                                        Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = "Move", tint = RealmeAmber, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onShareFile(entry) }) {
                                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = EmeraldMint, modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(onClick = {
                                    renameTarget = entry
                                    renameText = entry.name
                                }) {
                                    Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = "Rename", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { deleteTarget = entry }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolder) {
        AlertDialog(
            onDismissRequest = { showNewFolder = false },
            containerColor = ObsidianSurface,
            title = { Text("Create Folder", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateFolder(newFolderName)
                    newFolderName = ""
                    showNewFolder = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewFolder = false }) { Text("Cancel") } }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = ObsidianSurface,
            title = { Text("Rename", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("New name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameEntry(target, renameText)
                    renameTarget = null
                }) { Text("Rename") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = ObsidianSurface,
            title = { Text("Delete ${if (target.isDirectory) "Folder" else "File"}?", color = Color.White) },
            text = { Text("Permanently delete '${target.name}' from device storage?", color = TextSecondary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    onClick = {
                        onDeleteEntry(target)
                        deleteTarget = null
                    }
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}
