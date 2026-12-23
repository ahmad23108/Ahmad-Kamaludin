package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HondaMasterData
import com.example.data.MilCode
import com.example.ui.components.CompactTag
import com.example.ui.components.MotoCekCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusChip
import com.example.ui.theme.HondaRed
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalMotoCekExtras
import com.example.ui.theme.MilChamberBg
import com.example.ui.theme.MilLampCenter
import com.example.ui.theme.MilLampGlow
import com.example.ui.theme.MilLampOff
import com.example.ui.theme.StatusWarningBright
import kotlinx.coroutines.launch

@Composable
fun MilScreen(
    milLong: Int,
    milShort: Int,
    isLampOn: Boolean,
    isSimulating: Boolean,
    statusText: String,
    onAdjustLong: (Int) -> Unit,
    onAdjustShort: (Int) -> Unit,
    onSimulate: () -> Unit,
    onStopSimulate: () -> Unit,
    onTestCode: (Int) -> Unit,
    contentPadding: PaddingValues
) {
    val extras = LocalMotoCekExtras.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val totalCode = milLong * 10 + milShort
    val matchedCode = HondaMasterData.milByCode(totalCode)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 92.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Intro Card
        item {
            MotoCekCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extras.warningBg,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = extras.warningContent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Pembaca Kedipan Lampu MIL PGM-FI",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hitung kedipan lampu injeksi kuning di spidometer",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = extras.warningBg,
                            border = BorderStroke(1.dp, extras.warningContent.copy(alpha = 0.25f))
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text(
                                    "Kedipan Panjang",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extras.warningContent
                                )
                                Text(
                                    "±1,3 detik = Nilai 10",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.warningContent.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = extras.subtleSurface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text(
                                    "Kedipan Pendek",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "±0,3 detik = Nilai 1",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Contoh: 1 Panjang + 2 Pendek = 10 + 2 = Kode MIL 12 (Injektor).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Simulator Card
        item {
            MotoCekCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kalkulator & Simulator Kedipan",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusChip(
                            text = statusText,
                            backgroundColor = if (isSimulating) extras.warningBg else extras.subtleSurface,
                            contentColor = if (isSimulating) extras.warningContent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Dark Speedometer Chamber
                    val lampColor by animateColorAsState(
                        targetValue = if (isLampOn) MilLampGlow else MilLampOff,
                        animationSpec = tween(durationMillis = 85),
                        label = "lampColor"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isLampOn) Color(0xFF451A03) else Color(0xFF64748B),
                        animationSpec = tween(durationMillis = 85),
                        label = "iconTint"
                    )
                    val lampScale by animateFloatAsState(
                        targetValue = if (isLampOn) 1.08f else 1f,
                        animationSpec = tween(durationMillis = 90),
                        label = "lampScale"
                    )
                    val glowRadius by animateDpAsState(
                        targetValue = if (isLampOn) 56.dp else 0.dp,
                        animationSpec = tween(durationMillis = 90),
                        label = "glowRadius"
                    )
                    val milCd = stringResource(R.string.cd_mil_lamp)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = milCd },
                        shape = RoundedCornerShape(18.dp),
                        color = MilChamberBg,
                        border = BorderStroke(1.dp, Color(0xFF1E293B))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(92.dp)
                                    .drawBehind {
                                        if (glowRadius.value > 0f) {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        MilLampGlow.copy(alpha = 0.72f),
                                                        MilLampGlow.copy(alpha = 0.25f),
                                                        Color.Transparent
                                                    ),
                                                    radius = glowRadius.toPx() + 26.dp.toPx()
                                                )
                                            )
                                        }
                                    }
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = lampColor,
                                    border = BorderStroke(
                                        4.dp,
                                        if (isLampOn) MilLampCenter else Color(0xFF334155)
                                    ),
                                    modifier = Modifier
                                        .size(68.dp)
                                        .scale(lampScale)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "TOTAL KODE MIL",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8),
                                letterSpacing = 1.6.sp
                            )
                            Text(
                                text = totalCode.toString(),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = Color.White,
                                modifier = Modifier.testTag("mil_total_code")
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Steppers
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MilStepperCard(
                            label = "Panjang (×10)",
                            value = milLong,
                            enabled = !isSimulating,
                            onDecrement = { onAdjustLong(-1) },
                            onIncrement = { onAdjustLong(1) },
                            modifier = Modifier.weight(1f),
                            testTagPrefix = "mil_long"
                        )
                        MilStepperCard(
                            label = "Pendek (×1)",
                            value = milShort,
                            enabled = !isSimulating,
                            onDecrement = { onAdjustShort(-1) },
                            onIncrement = { onAdjustShort(1) },
                            modifier = Modifier.weight(1f),
                            testTagPrefix = "mil_short"
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = if (isSimulating) onStopSimulate else onSimulate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mil_simulate_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSimulating) MaterialTheme.colorScheme.onSurface else StatusWarningBright,
                            contentColor = if (isSimulating) MaterialTheme.colorScheme.surface else Color(0xFF451A03)
                        )
                    ) {
                        Icon(
                            imageVector = if (isSimulating) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSimulating) "Hentikan Simulasi" else "Simulasikan Kedipan",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Diagnosis Output
                    if (matchedCode != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = extras.warningBg,
                            border = BorderStroke(1.dp, extras.warningContent.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Kode ${matchedCode.code}: ${matchedCode.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = extras.warningContent
                                )
                                Text(
                                    text = "Dampak: ${matchedCode.impact}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Penanganan: ${matchedCode.action}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = extras.subtleSurface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Text(
                                text = "Kode $totalCode tidak ada di daftar standar PGM-FI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Reference Header
        item {
            SectionHeaderRow(
                title = "Referensi 12 Kode MIL Honda PGM-FI",
                trailing = "${HondaMasterData.milCodes.size} kode"
            )
        }

        items(HondaMasterData.milCodes, key = { it.code }) { mil ->
            MilReferenceCard(
                mil = mil,
                isSelected = mil.code == totalCode,
                onTestClick = {
                    onTestCode(mil.code)
                    scope.launch { listState.animateScrollToItem(1) }
                }
            )
        }
    }
}

@Composable
private fun MilStepperCard(
    label: String,
    value: Int,
    enabled: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val extras = LocalMotoCekExtras.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = extras.subtleSurface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDecrement,
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_minus")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurangi $label",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = value.toString(),
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    onClick = onIncrement,
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    color = HondaRed,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_plus")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah $label",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilReferenceCard(
    mil: MilCode,
    isSelected: Boolean,
    onTestClick: () -> Unit
) {
    val extras = LocalMotoCekExtras.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) StatusWarningBright else extras.cardBorder.copy(alpha = 0.85f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactTag(
                        text = "Kode ${mil.code}",
                        backgroundColor = StatusWarningBright,
                        contentColor = Color(0xFF451A03)
                    )
                    Text(
                        text = mil.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = mil.desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                onClick = onTestClick,
                shape = RoundedCornerShape(999.dp),
                color = extras.subtleSurface,
                border = BorderStroke(1.dp, extras.cardBorder),
                modifier = Modifier.height(48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Tes",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
