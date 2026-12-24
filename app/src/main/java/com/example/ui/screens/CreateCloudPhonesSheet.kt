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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CountryCatalog
import com.example.data.model.CountryProfile
import com.example.data.model.DeviceBrand
import com.example.data.model.DeviceCatalog
import com.example.data.model.DeviceTemplate
import com.example.data.model.NumberRangeOption
import com.example.data.model.PerformanceProfile
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.InfinixGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.RealmeAmber
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCloudPhonesSheet(
    totalFleetCount: Int,
    onDismiss: () -> Unit,
    onCreateBatch: (
        template: DeviceTemplate,
        batchCount: Int,
        namePrefix: String,
        ramGb: Int,
        performanceMode: PerformanceProfile,
        openInMiniDesktop: Boolean,
        country: CountryProfile,
        numberRange: NumberRangeOption
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedBrand by remember { mutableStateOf(DeviceBrand.INFINIX) }
    val brandTemplates = remember(selectedBrand) { DeviceCatalog.forBrand(selectedBrand) }
    var selectedTemplate by remember(selectedBrand) { mutableStateOf(brandTemplates.first()) }
    var batchCount by remember { mutableIntStateOf(2) }
    var selectedRamGb by remember { mutableIntStateOf(selectedTemplate.defaultRamGb) }
    var selectedPerf by remember { mutableStateOf(PerformanceProfile.SMOOTH_120) }
    var namePrefix by remember(selectedBrand) {
        mutableStateOf("${selectedBrand.displayName} Cloud")
    }
    var openInMiniDesktop by remember { mutableStateOf(true) }

    var countryQuery by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf(CountryCatalog.defaultCountry()) }
    var selectedRange by remember(selectedCountry.code) { mutableStateOf(selectedCountry.ranges.first()) }
    var previewNumber by remember(selectedCountry.code, selectedRange.id) {
        mutableStateOf(CountryCatalog.generatePhoneNumber(selectedCountry, selectedRange))
    }

    val filteredCountries = remember(countryQuery) {
        if (countryQuery.isBlank()) {
            CountryCatalog.countries
        } else {
            CountryCatalog.countries.filter {
                it.name.contains(countryQuery, ignoreCase = true) ||
                    it.dialCode.contains(countryQuery, ignoreCase = true) ||
                    it.code.contains(countryQuery, ignoreCase = true)
            }
        }
    }

    val countColors = remember {
        listOf(SkyAzure, CyberCyan, AuroraPurple, NeonPink, InfinixGreen)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Colorful Header Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(CyberCyan, AuroraPurple, NeonPink))
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                CyberCyan.copy(alpha = 0.16f),
                                AuroraPurple.copy(alpha = 0.16f),
                                NeonPink.copy(alpha = 0.12f)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Provision Cloud Phones",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Unlimited Fleet ($totalFleetCount active) • Country SIM & Android 14",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
                    )
                }
            }

            // 1. Brand Selector: Infinix 14 vs Realme 14
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepSectionTitle(step = "1", title = "Device OS (Android 14 Update)", accent = InfinixGreen)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeviceBrand.entries.forEach { brand ->
                        val isSelected = brand == selectedBrand
                        Surface(
                            color = if (isSelected) brand.accentColor.copy(alpha = 0.22f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) brand.accentColor else brand.accentColor.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedBrand = brand
                                    val first = DeviceCatalog.forBrand(brand).first()
                                    selectedTemplate = first
                                    selectedRamGb = first.defaultRamGb
                                    namePrefix = "${brand.displayName} Cloud"
                                }
                                .testTag("brand_${brand.id.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = brand.accentColor
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = brand.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${brand.osSkin} • ${brand.androidVersion}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = brand.accentColor
                                )
                            }
                        }
                    }
                }
            }

            // 2. Model Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepSectionTitle(
                    step = "2",
                    title = "Select ${selectedBrand.displayName} 14 Model",
                    accent = selectedBrand.accentColor
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(brandTemplates, key = { it.id }) { model ->
                        val selected = model.id == selectedTemplate.id
                        Surface(
                            color = if (selected) selectedBrand.accentColor.copy(alpha = 0.14f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) selectedBrand.accentColor else ObsidianCardBorder
                            ),
                            modifier = Modifier
                                .width(196.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedTemplate = model
                                    selectedRamGb = model.defaultRamGb
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = model.modelName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = selectedBrand.accentColor
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = model.chipset,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = selectedBrand.accentColor
                                )
                                Text(
                                    text = model.displaySpec,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Country Name, Flag & Number Range (Never International!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepSectionTitle(
                    step = "3",
                    title = "Country, Flag & Number Range",
                    accent = NeonPink
                )

                OutlinedTextField(
                    value = countryQuery,
                    onValueChange = { countryQuery = it },
                    placeholder = { Text("Search country (e.g. Bangladesh, India, USA...)") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = NeonPink)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = ObsidianCardBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(filteredCountries, key = { it.code }) { country ->
                        val isSelected = country.code == selectedCountry.code
                        val cColor = Color(country.accentColorHex)
                        Surface(
                            color = if (isSelected) cColor.copy(alpha = 0.22f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) cColor else cColor.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedCountry = country
                                    selectedRange = country.ranges.first()
                                    previewNumber = CountryCatalog.generatePhoneNumber(country, selectedRange)
                                }
                                .testTag("country_${country.code.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = country.flag, fontSize = 18.sp)
                                Column {
                                    Text(
                                        text = country.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${country.code} • ${country.dialCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Number Range Chips for selected country
                val countryAccent = Color(selectedCountry.accentColorHex)
                Text(
                    text = "${selectedCountry.flag} ${selectedCountry.name} Number Range (${selectedCountry.dialCode})",
                    style = MaterialTheme.typography.labelMedium,
                    color = countryAccent,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedCountry.ranges, key = { it.id }) { range ->
                        val isRangeSelected = range.id == selectedRange.id
                        Surface(
                            color = if (isRangeSelected) countryAccent else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isRangeSelected) countryAccent else countryAccent.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedRange = range
                                    previewNumber = CountryCatalog.generatePhoneNumber(selectedCountry, range)
                                }
                                .testTag("range_${range.id}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                Text(
                                    text = range.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isRangeSelected) ObsidianBg else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = range.carrierHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isRangeSelected) ObsidianBg.copy(alpha = 0.8f) else countryAccent
                                )
                            }
                        }
                    }
                }

                // Generated Number Preview Card
                Surface(
                    color = countryAccent.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, countryAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = selectedCountry.flag, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${selectedCountry.name} • Range ${selectedRange.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = countryAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = previewNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                previewNumber = CountryCatalog.generatePhoneNumber(selectedCountry, selectedRange)
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(countryAccent.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Generate New Number",
                                tint = countryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 4. Min 1 Max 5 Batch Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepSectionTitle(step = "4", title = "Cloud Phones to Create", accent = CyberCyan)
                    Text(
                        text = "Min 1 • Max 5",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (DeviceCatalog.MIN_BATCH_COUNT..DeviceCatalog.MAX_BATCH_COUNT).forEach { count ->
                        val active = count == batchCount
                        val chipColor = countColors[(count - 1).coerceIn(countColors.indices)]
                        Surface(
                            color = if (active) chipColor else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (active) chipColor else chipColor.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { batchCount = count }
                                .testTag("batch_count_$count")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) ObsidianBg else chipColor
                                )
                            }
                        }
                    }
                }
            }

            // 5. Smoothness & RAM
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("RAM Profile", style = MaterialTheme.typography.labelLarge, color = SkyAzure)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(8, 12, 16).forEach { ram ->
                            val selected = selectedRamGb == ram
                            Surface(
                                color = if (selected) SkyAzure else ObsidianSurfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SkyAzure.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedRamGb = ram }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${ram}G",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ObsidianBg else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Smooth Engine", style = MaterialTheme.typography.labelLarge, color = AuroraPurple)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PerformanceProfile.entries.forEach { profile ->
                            val selected = selectedPerf == profile
                            val pColor = when (profile) {
                                PerformanceProfile.SMOOTH_120 -> AuroraPurple
                                PerformanceProfile.BALANCED_90 -> CyberCyan
                                PerformanceProfile.ECO_60 -> EmeraldMint
                            }
                            Surface(
                                color = if (selected) pColor else ObsidianSurfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, pColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedPerf = profile }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${profile.refreshRateHz}Hz",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) ObsidianBg else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = namePrefix,
                onValueChange = { namePrefix = it },
                label = { Text("Device Label Prefix") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = ObsidianCardBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                color = CyberCyan.copy(alpha = 0.1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Launch in Mini Desktop",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Opens up to 5 floating mini windows smoothly",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = openInMiniDesktop,
                        onCheckedChange = { openInMiniDesktop = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBg,
                            checkedTrackColor = CyberCyan
                        )
                    )
                }
            }

            Button(
                onClick = {
                    onCreateBatch(
                        selectedTemplate,
                        batchCount,
                        namePrefix,
                        selectedRamGb,
                        selectedPerf,
                        openInMiniDesktop,
                        selectedCountry,
                        selectedRange
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(selectedBrand.accentColor, CyberCyan, AuroraPurple)
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .testTag("confirm_create_phones_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, tint = ObsidianBg)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${selectedCountry.flag} Create $batchCount ${selectedBrand.displayName} 14 Phone${if (batchCount > 1) "s" else ""}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBg
                    )
                }
            }
        }
    }
}

@Composable
private fun StepSectionTitle(step: String, title: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelSmall,
                color = ObsidianBg,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}
