package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.DeviceBrand
import com.example.data.model.InstalledVirtualAppEntity
import com.example.ui.components.HostAppIcon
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
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextSecondary
import com.example.util.HostAppTransferHelper
import com.example.util.InstalledHostApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Composable
fun CloudAppsHubScreen(
    phones: List<CloudPhoneEntity>,
    customCloudApps: List<CustomCloudAppEntity>,
    hostApps: List<InstalledHostApp>,
    observeInstalledApps: (Long) -> Flow<List<InstalledVirtualAppEntity>> = { flowOf(emptyList()) },
    onTransferHostApp: (Long, InstalledHostApp) -> Unit = { _, _ -> },
    onOpenTransferredApp: (Long, String) -> Unit = { _, _ -> },
    onAddCustomApp: (String, String, String, Long) -> Unit,
    onDeleteCustomApp: (Long) -> Unit,
    onLaunchInMiniDesktop: (Long, CustomCloudAppEntity) -> Unit,
    onPinAppToHomeScreen: (CloudPhoneEntity, CustomCloudAppEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPhoneId by remember(phones) { mutableStateOf(phones.firstOrNull()?.id) }
    val targetPhone = remember(phones, selectedPhoneId) {
        phones.firstOrNull { it.id == selectedPhoneId } ?: phones.firstOrNull()
    }

    var newAppName by remember { mutableStateOf("") }
    var newAppUrl by remember { mutableStateOf("") }
    var transferQuery by remember { mutableStateOf("") }
    val targetInstalledApps by remember(targetPhone?.id) {
        targetPhone?.let { observeInstalledApps(it.id) } ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val installedKeys = remember(targetInstalledApps) {
        targetInstalledApps.map { it.appKey }.toSet()
    }
    val filteredHostApps = remember(hostApps, transferQuery) {
        hostApps.filter {
            transferQuery.isBlank() ||
                it.label.contains(transferQuery, ignoreCase = true) ||
                it.packageName.contains(transferQuery, ignoreCase = true)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(NeonPink, AuroraPurple, CyberCyan))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        NeonPink.copy(alpha = 0.16f),
                                        AuroraPurple.copy(alpha = 0.14f),
                                        ObsidianSurface
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Cloud Apps & Home Shortcuts",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Run web apps smoothly inside Infinix / Realme 14 or pin any app onto your Android Home Screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Target Cloud Phone Selector
            if (phones.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Target Cloud Phone",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(phones, key = { "target_${it.id}" }) { phone ->
                                val brand = DeviceBrand.fromId(phone.brand)
                                val selected = targetPhone?.id == phone.id
                                Surface(
                                    color = if (selected) brand.accentColor.copy(alpha = 0.22f) else ObsidianSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) brand.accentColor else brand.accentColor.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedPhoneId = phone.id }
                                ) {
                                    Text(
                                        text = "${phone.name} (${brand.displayName})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) brand.accentColor else Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Add Custom Cloud Web App
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Add Cloud App Shortcut",
                            style = MaterialTheme.typography.titleMedium,
                            color = SkyAzure,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = newAppName,
                            onValueChange = { newAppName = it },
                            label = { Text("App Name (e.g. Facebook, Telegram)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SkyAzure,
                                unfocusedBorderColor = ObsidianCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newAppUrl,
                            onValueChange = { newAppUrl = it },
                            label = { Text("App URL (e.g. m.facebook.com)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = ObsidianCardBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (newAppName.isNotBlank() && newAppUrl.isNotBlank()) {
                                    onAddCustomApp(newAppName, newAppUrl, "Cloud Web", 0xFFEC4899)
                                    newAppName = ""
                                    newAppUrl = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(SkyAzure, AuroraPurple, NeonPink)),
                                    RoundedCornerShape(12.dp)
                                )
                                .testTag("add_cloud_app_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add to Cloud Phone Apps", color = ObsidianBg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Cloud Web Apps List
            item {
                Text(
                    text = "Cloud Apps (${customCloudApps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonPink,
                    fontWeight = FontWeight.Bold
                )
            }
            items(customCloudApps, key = { "hub_app_${it.id}" }) { app ->
                val badge = Color(app.badgeColorHex)
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, badge.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(badge.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = app.name.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = badge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = app.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (targetPhone != null) {
                            IconButton(
                                onClick = { onLaunchInMiniDesktop(targetPhone.id, app) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DesktopWindows,
                                    contentDescription = "Open ${app.name} in Mini Desktop",
                                    tint = CyberCyan
                                )
                            }
                            IconButton(
                                onClick = { onPinAppToHomeScreen(targetPhone, app) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PushPin,
                                    contentDescription = "Pin ${app.name} to Home Screen",
                                    tint = SolarGold
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteCustomApp(app.id) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove ${app.name}",
                                tint = CoralRose
                            )
                        }
                    }
                }
            }

            // Transfer Mobile Apps to Cloud Phone (100% Isolated — Never Opens Host App)
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DriveFileMove,
                            contentDescription = null,
                            tint = EmeraldMint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Transfer Mobile Apps to Cloud (${hostApps.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = InfinixGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = InfinixGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Copied apps keep their real name & logo inside ${targetPhone?.name ?: "Cloud Phone"} and NEVER redirect to your real phone.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    OutlinedTextField(
                        value = transferQuery,
                        onValueChange = { transferQuery = it },
                        placeholder = { Text("Search mobile apps to transfer...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldMint,
                            unfocusedBorderColor = ObsidianCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            items(filteredHostApps, key = { "host_${it.packageName}" }) { hostApp ->
                val appKey = HostAppTransferHelper.appKeyForHost(hostApp.packageName)
                val isAdded = installedKeys.contains(appKey)
                val targetUrl = remember(hostApp.packageName, hostApp.label) {
                    HostAppTransferHelper.resolveCloudUrl(hostApp.packageName, hostApp.label)
                }
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isAdded) InfinixGreen.copy(alpha = 0.55f) else EmeraldMint.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HostAppIcon(
                            hostApp = hostApp,
                            fallbackLabel = hostApp.label,
                            fallbackColor = EmeraldMint,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hostApp.label,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isAdded) "Added to ${targetPhone?.name ?: "Cloud"} • Isolated" else hostApp.packageName,
                                color = if (isAdded) InfinixGreen else TextSecondary,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (targetPhone != null) {
                            if (isAdded) {
                                Surface(
                                    color = InfinixGreen.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenTransferredApp(targetPhone.id, targetUrl) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = InfinixGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Open Cloud", style = MaterialTheme.typography.labelSmall, color = InfinixGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Surface(
                                    color = EmeraldMint,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onTransferHostApp(targetPhone.id, hostApp) }
                                ) {
                                    Text(
                                        text = "Transfer",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ObsidianBg,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
