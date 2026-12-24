package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CountryCatalog
import com.example.data.model.DeviceBrand
import com.example.data.model.DeviceCatalog
import com.example.data.model.PerformanceProfile
import com.example.data.model.VirtualAppId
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
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.RealmeCoral
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextSecondary
import com.example.util.HostMemoryTelemetry

@Composable
fun FleetDashboardScreen(
    phones: List<CloudPhoneEntity>,
    miniDesktopCount: Int,
    brandFilter: DeviceBrand?,
    memoryTelemetry: HostMemoryTelemetry,
    onSelectBrandFilter: (DeviceBrand?) -> Unit,
    onOpenCreateSheet: () -> Unit,
    onBootFullScreen: (Long) -> Unit,
    onOpenMiniDesktop: (Long) -> Unit,
    onFloatOutsideApp: (Long) -> Unit,
    onCopyPhone: (CloudPhoneEntity) -> Unit,
    onToggleMirrorSync: (CloudPhoneEntity) -> Unit,
    onPinToHomeScreen: (CloudPhoneEntity) -> Unit,
    onDeletePhone: (Long) -> Unit,
    isAdmin: Boolean = false,
    deviceKey: String = "",
    onOpenAdminPanel: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val filteredPhones = if (brandFilter == null) {
        phones
    } else {
        phones.filter { it.brand.equals(brandFilter.id, ignoreCase = true) }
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
                HeroFleetBanner(
                    totalPhones = phones.size,
                    miniDesktopCount = miniDesktopCount,
                    memoryTelemetry = memoryTelemetry,
                    isAdmin = isAdmin,
                    deviceKey = deviceKey,
                    onOpenAdminPanel = onOpenAdminPanel,
                    onSignOut = onSignOut,
                    onCreateClick = onOpenCreateSheet
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = brandFilter == null,
                            onClick = { onSelectBrandFilter(null) },
                            label = { Text("All Fleet (${phones.size})", fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianSurfaceVariant,
                                labelColor = TextSecondary,
                                selectedContainerColor = AuroraPurple.copy(alpha = 0.25f),
                                selectedLabelColor = CyberCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = brandFilter == null,
                                borderColor = ObsidianCardBorder,
                                selectedBorderColor = CyberCyan
                            )
                        )
                    }
                    items(DeviceBrand.entries) { brand ->
                        val count = phones.count { it.brand == brand.id }
                        FilterChip(
                            selected = brandFilter == brand,
                            onClick = {
                                onSelectBrandFilter(if (brandFilter == brand) null else brand)
                            },
                            label = { Text("${brand.displayName} 14 ($count)", fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianSurfaceVariant,
                                labelColor = brand.accentColor.copy(alpha = 0.8f),
                                selectedContainerColor = brand.accentColor.copy(alpha = 0.24f),
                                selectedLabelColor = brand.accentColor
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = brandFilter == brand,
                                borderColor = brand.accentColor.copy(alpha = 0.35f),
                                selectedBorderColor = brand.accentColor
                            )
                        )
                    }
                }
            }

            if (filteredPhones.isEmpty()) {
                item {
                    EmptyFleetCard(onOpenCreateSheet = onOpenCreateSheet)
                }
            } else {
                items(filteredPhones, key = { it.id }) { phone ->
                    CloudPhoneFleetCard(
                        phone = phone,
                        onBootFullScreen = { onBootFullScreen(phone.id) },
                        onOpenMiniDesktop = { onOpenMiniDesktop(phone.id) },
                        onFloatOutsideApp = { onFloatOutsideApp(phone.id) },
                        onCopyPhone = { onCopyPhone(phone) },
                        onToggleMirrorSync = { onToggleMirrorSync(phone) },
                        onPinToHomeScreen = { onPinToHomeScreen(phone) },
                        onDelete = { onDeletePhone(phone.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroFleetBanner(
    totalPhones: Int,
    miniDesktopCount: Int,
    memoryTelemetry: HostMemoryTelemetry,
    isAdmin: Boolean,
    deviceKey: String,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    onCreateClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(listOf(CyberCyan, AuroraPurple, NeonPink))
        ),
        color = ObsidianSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner_1795454507625),
                contentDescription = "CloudPhone Virtual Fleet Command Center",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(24.dp))
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianBg.copy(alpha = 0.55f),
                                Color(0xFF150D2C).copy(alpha = 0.85f),
                                ObsidianBg.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CLOUDPHONE 14 • AURORA OS",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Unlimited Virtual Nodes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Infinix XOS 14 & Realme UI 5.0 • Country Flag, Range & OTP Ready",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isAdmin) {
                            Surface(
                                shape = CircleShape,
                                color = SolarGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, SolarGold),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenAdminPanel)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Admin Control",
                                        tint = SolarGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Admin",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolarGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else if (deviceKey.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = InfinixGreen.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, InfinixGreen.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "Key ✓",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InfinixGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = ObsidianSurfaceVariant.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ObsidianCardBorder),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onSignOut)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Sign Out",
                                    tint = CoralRose,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBadge(
                        label = "Fleet",
                        value = "$totalPhones ∞",
                        accent = SkyAzure,
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        label = "Mini Desktop",
                        value = "$miniDesktopCount / ${DeviceCatalog.MAX_ACTIVE_MINI_DESKTOPS}",
                        accent = EmeraldMint,
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        label = "Free RAM",
                        value = "${memoryTelemetry.availableRamMb}MB",
                        accent = SolarGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onCreateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            Brush.horizontalGradient(listOf(CyberCyan, AuroraPurple, NeonPink)),
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("hero_create_phones_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = ObsidianBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Create 1–5 Cloud Phones (Infinix / Realme 14)",
                            color = ObsidianBg,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CloudPhoneFleetCard(
    phone: CloudPhoneEntity,
    onBootFullScreen: () -> Unit,
    onOpenMiniDesktop: () -> Unit,
    onFloatOutsideApp: () -> Unit,
    onCopyPhone: () -> Unit,
    onToggleMirrorSync: () -> Unit,
    onPinToHomeScreen: () -> Unit,
    onDelete: () -> Unit
) {
    val brand = DeviceBrand.fromId(phone.brand)
    val perf = PerformanceProfile.fromId(phone.performanceMode)
    val activeApp = VirtualAppId.fromId(phone.activeAppId)
    val country = CountryCatalog.findByCode(phone.countryCode)
    val countryAccent = Color(country.accentColorHex)
    val hasSyncGroup = !phone.syncGroupId.isNullOrBlank()

    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                if (hasSyncGroup && phone.isMirrorSyncEnabled) {
                    listOf(InfinixGreen, CyberCyan)
                } else {
                    listOf(brand.accentColor.copy(alpha = 0.7f), AuroraPurple.copy(alpha = 0.55f))
                }
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phone_card_${phone.id}")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            brand.accentColor.copy(alpha = 0.08f),
                            ObsidianSurface
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        brand.accentColor.copy(alpha = 0.3f),
                                        brand.secondaryColor.copy(alpha = 0.2f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = brand.displayName,
                            tint = brand.accentColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = phone.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (phone.isRunning) InfinixGreen else Color.Gray)
                            )
                        }
                        Text(
                            text = "${phone.modelName} • ${phone.osSkin}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = brand.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasSyncGroup) {
                        Surface(
                            color = if (phone.isMirrorSyncEnabled) InfinixGreen.copy(alpha = 0.2f) else ObsidianSurfaceVariant,
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (phone.isMirrorSyncEnabled) InfinixGreen else ObsidianCardBorder
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onToggleMirrorSync)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = "Mirror Sync",
                                    tint = if (phone.isMirrorSyncEnabled) InfinixGreen else TextSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (phone.isMirrorSyncEnabled) "SYNC" else "PAUSED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (phone.isMirrorSyncEnabled) InfinixGreen else TextSecondary
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete ${phone.name}",
                            tint = RealmeCoral
                        )
                    }
                }
            }

            // Country Flag, Country Name, Number Range & Formatted Number Strip
            Surface(
                color = countryAccent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, countryAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = country.flag, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${country.name} (${country.dialCode}) • Range ${phone.numberRange}",
                                style = MaterialTheme.typography.labelSmall,
                                color = countryAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = phone.phoneNumber,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                    if (phone.accountVerified) {
                        Surface(
                            color = InfinixGreen.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "Account Verified",
                                    tint = InfinixGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "OTP ✓",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InfinixGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Colorful Spec Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecTag(icon = Icons.Filled.Memory, text = "${phone.ramGb}GB", accent = SkyAzure)
                SpecTag(icon = Icons.Filled.Speed, text = "${perf.refreshRateHz}Hz", accent = AuroraPurple)
                SpecTag(
                    icon = Icons.Filled.DesktopWindows,
                    text = activeApp.label,
                    accent = NeonPink
                )
            }

            // Vibrant Multi-Color Action Row: Boot OS | Mini | Copy | Float | Pin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onBootFullScreen,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(46.dp)
                        .background(
                            Brush.horizontalGradient(listOf(brand.accentColor, brand.secondaryColor)),
                            RoundedCornerShape(12.dp)
                        )
                        .testTag("boot_phone_${phone.id}")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Boot", color = ObsidianBg, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }

                Surface(
                    color = SkyAzure.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .weight(1.0f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenMiniDesktop)
                        .testTag("mini_desktop_${phone.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.DesktopWindows, contentDescription = null, tint = SkyAzure, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mini", color = SkyAzure, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                Surface(
                    color = AuroraPurple.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AuroraPurple.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCopyPhone)
                        .testTag("copy_phone_${phone.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy ${phone.name}",
                            tint = AuroraPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    color = EmeraldMint.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onFloatOutsideApp)
                        .testTag("float_outside_${phone.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PictureInPictureAlt,
                            contentDescription = "Float ${phone.name} Outside App",
                            tint = EmeraldMint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    color = SolarGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPinToHomeScreen)
                        .testTag("pin_home_${phone.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pin ${phone.name} to Android Home Screen",
                            tint = SolarGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    accent: Color
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = text, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EmptyFleetCard(onOpenCreateSheet: () -> Unit) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(CyberCyan, AuroraPurple))),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PhoneAndroid,
                contentDescription = null,
                tint = CyberCyan,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "No Cloud Phones in this filter",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Text(
                text = "Create 1 to 5 Infinix or Realme Android 14 virtual phones anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Button(
                onClick = onOpenCreateSheet,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan)
            ) {
                Text("Create Cloud Phones", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
        }
    }
}
