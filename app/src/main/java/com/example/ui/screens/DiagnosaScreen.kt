package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HondaMasterData
import com.example.data.HondaModel
import com.example.ui.components.CompactTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MotoCekCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.HondaRed
import com.example.ui.theme.HondaRedAccent
import com.example.ui.theme.HondaRedDeep
import com.example.ui.theme.LocalMotoCekExtras
import com.example.ui.theme.StatusWarningBright

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosaScreen(
    motorFilter: String,
    searchQuery: String,
    wizardMotorId: String?,
    wizardCategory: String?,
    onOpenVoice: () -> Unit,
    onMotorFilterChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onWizardMotorChange: (String?) -> Unit,
    onWizardCategoryChange: (String?) -> Unit,
    onOpenMotorDetail: (motorId: String, symptomId: String?) -> Unit,
    contentPadding: PaddingValues
) {
    val extras = LocalMotoCekExtras.current

    val filteredModels = remember(motorFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        HondaMasterData.models.filter { model ->
            if (motorFilter != "Semua" && model.category != motorFilter) return@filter false
            if (q.isEmpty()) return@filter true
            if (model.name.lowercase().contains(q) ||
                model.category.lowercase().contains(q) ||
                model.cooling.lowercase().contains(q)
            ) return@filter true
            HondaMasterData.symptomsFor(model).any { s ->
                s.title.lowercase().contains(q) || s.keywords.any { it.contains(q) }
            }
        }
    }

    val wizardMotor = remember(wizardMotorId) {
        wizardMotorId?.let { HondaMasterData.modelById(it) }
    }
    val wizardMatches = remember(wizardMotor, wizardCategory) {
        if (wizardMotor == null || wizardCategory == null) emptyList()
        else HondaMasterData.symptomsFor(wizardMotor).filter { it.category == wizardCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 92.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // HERO: Voice Diagnostic Assistant Card
        item {
            VoiceHeroBanner(onClick = onOpenVoice)
        }

        // Quick Diagnosis Wizard
        item {
            MotoCekCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Deteksi Cepat (Wizard)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pilih tipe motor & kategori gejala secara instan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    var motorMenuExpanded by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "1. Pilih Tipe Motor Honda",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ExposedDropdownMenuBox(
                            expanded = motorMenuExpanded,
                            onExpandedChange = { motorMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = wizardMotor?.let { "${it.name} (${it.category})" } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                placeholder = {
                                    Text(
                                        "-- Pilih Model Motor Honda --",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(motorMenuExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = extras.subtleSurface,
                                    focusedContainerColor = extras.subtleSurface,
                                    unfocusedBorderColor = extras.cardBorder
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("wizard_motor_select")
                            )
                            ExposedDropdownMenu(
                                expanded = motorMenuExpanded,
                                onDismissRequest = { motorMenuExpanded = false }
                            ) {
                                HondaMasterData.models.forEach { m ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${m.name} (${m.category})",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        },
                                        onClick = {
                                            onWizardMotorChange(m.id)
                                            motorMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    var catMenuExpanded by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "2. Pilih Kategori Gejala",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ExposedDropdownMenuBox(
                            expanded = catMenuExpanded,
                            onExpandedChange = { catMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = wizardCategory.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                placeholder = {
                                    Text(
                                        "-- Pilih Kategori Masalah --",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catMenuExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = extras.subtleSurface,
                                    focusedContainerColor = extras.subtleSurface,
                                    unfocusedBorderColor = extras.cardBorder
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("wizard_category_select")
                            )
                            ExposedDropdownMenu(
                                expanded = catMenuExpanded,
                                onDismissRequest = { catMenuExpanded = false }
                            ) {
                                HondaMasterData.symptomCategories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat, style = MaterialTheme.typography.bodyMedium) },
                                        onClick = {
                                            onWizardCategoryChange(cat)
                                            catMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = wizardMotor != null && wizardCategory != null) {
                        if (wizardMotor != null && wizardCategory != null) {
                            if (wizardMatches.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = extras.subtleSurface,
                                    border = BorderStroke(1.dp, extras.cardBorder)
                                ) {
                                    Text(
                                        text = "Kategori $wizardCategory tidak tersedia pada ${wizardMotor.name}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = extras.criticalBg.copy(alpha = if (extras.isDark) 0.35f else 0.6f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        wizardMatches.forEach { s ->
                                            Surface(
                                                onClick = { onOpenMotorDetail(wizardMotor.id, s.id) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, extras.cardBorder)
                                            ) {
                                                Column(Modifier.padding(12.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.Top
                                                    ) {
                                                        Text(
                                                            text = s.title,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        SeverityBadge(s.severity)
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "Cek awal: ${s.selfCheck.firstOrNull().orEmpty()}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Spacer(Modifier.height(2.dp))
                                                    TextButton(
                                                        onClick = { onOpenMotorDetail(wizardMotor.id, s.id) },
                                                        contentPadding = PaddingValues(0.dp),
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        Text(
                                                            "Lihat Detail Lengkap",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Spacer(Modifier.width(4.dp))
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(16.dp)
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
            }
        }

        // Search Box
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        "Cari motor atau gejala (gredek, brebet, ISS, radiator)...",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = extras.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_motor_input")
            )
        }

        // Category Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HondaMasterData.motorFilters) { cat ->
                    val count = if (cat == "Semua") HondaMasterData.models.size
                    else HondaMasterData.models.count { it.category == cat }
                    val active = motorFilter == cat
                    Surface(
                        onClick = { onMotorFilterChange(cat) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) HondaRed else MaterialTheme.colorScheme.surface,
                        border = if (active) null else BorderStroke(1.dp, extras.cardBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("filter_chip_${cat.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "$cat ($count)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // List Header
        item {
            SectionHeaderRow(
                title = "Daftar Motor Honda",
                trailing = "${filteredModels.size} model"
            )
        }

        // Motor Cards
        if (filteredModels.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.TwoWheeler,
                    title = "Motor tidak ditemukan",
                    subtitle = "Coba kata kunci lain atau gunakan Asisten Suara di atas."
                )
            }
        } else {
            items(filteredModels, key = { it.id }) { model ->
                MotorModelCard(
                    model = model,
                    onClick = { onOpenMotorDetail(model.id, null) }
                )
            }
        }
    }
}

@Composable
private fun VoiceHeroBanner(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(HondaRed, HondaRedAccent, HondaRedDeep)
                    )
                )
                .drawBehind {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = 90.dp.toPx(),
                        center = Offset(size.width - 10.dp.toPx(), -10.dp.toPx())
                    )
                }
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(60.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(56.dp)
                            .align(Alignment.Center)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = HondaRed,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = StatusWarningBright,
                        shadowElevation = 2.dp,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = "ID",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Asisten Suara Diagnosa",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Ceritakan keluhan motor Anda dengan suara Bahasa Indonesia — otomatis terdeteksi & dibacakan!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(dotAlpha)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6EE7B7))
                            )
                            Text(
                                text = "Ketuk untuk Mulai Bicara",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MotorModelCard(
    model: HondaModel,
    onClick: () -> Unit
) {
    val extras = LocalMotoCekExtras.current
    val symptomCount = remember(model.id) { HondaMasterData.symptomsFor(model).size }
    val (catBg, catFg) = when (model.category) {
        "Matic" -> extras.criticalBg to MaterialTheme.colorScheme.primary
        "Bebek" -> extras.infoBg to extras.infoContent
        else -> MaterialTheme.colorScheme.onSurface to MaterialTheme.colorScheme.surface
    }

    MotoCekCard(
        onClick = onClick,
        modifier = Modifier.testTag("motor_card_${model.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompactTag(text = model.category, backgroundColor = catBg, contentColor = catFg)
                        if (model.cooling == "Cairan") {
                            CompactTag(
                                text = "Radiator",
                                backgroundColor = extras.coolingBg,
                                contentColor = extras.coolingContent
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = model.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = extras.subtleSurface
                ) {
                    Text(
                        text = "$symptomCount gejala",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = extras.cardBorder.copy(alpha = 0.7f))
            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                SpecColumn("Mesin", "${model.engine.substringBefore(" ")} cc", Modifier.weight(1f))
                SpecColumn("Transmisi", model.transmission, Modifier.weight(1f))
                SpecColumn("Oli", "±${model.oilCap}", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SpecColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
