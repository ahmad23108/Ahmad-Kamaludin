package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.BackupAndFormatHelper
import com.example.data.HondaMasterData
import com.example.data.VoiceAnalysisResult
import com.example.ui.theme.HondaRed
import com.example.ui.theme.HondaRedDark
import com.example.ui.theme.LocalMotoCekExtras
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusWarningBright
import com.example.ui.theme.WhatsAppGreen
import com.example.util.DeviceActions
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceAssistantSheet(
    transcript: String,
    result: VoiceAnalysisResult?,
    isSpeaking: Boolean,
    onTranscriptChange: (String) -> Unit,
    onAnalyze: (String?) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onOpenMotor: (motorId: String, symptomId: String) -> Unit,
    onCheckMil: (Int) -> Unit,
    onSaveHistory: () -> Unit,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val extras = LocalMotoCekExtras.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isListening by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Ketuk mikrofon lalu ceritakan keluhan motor Anda") }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                statusText = "Mendengarkan... Silakan bicara sekarang"
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
                statusText = "Memproses suara Anda..."
            }

            override fun onError(error: Int) {
                isListening = false
                statusText = "Suara belum terdeteksi. Anda bisa mengetik atau ketuk contoh cepat di bawah."
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    onTranscriptChange(text)
                    onAnalyze(text)
                    statusText = "Ketuk mikrofon untuk bicara lagi"
                } else {
                    statusText = "Coba ulangi atau ketik keluhan di bawah."
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    onTranscriptChange(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
            onStopSpeak()
        }
    }

    fun startSpeech() {
        if (speechRecognizer == null) {
            statusText = "Perangkat ini tidak mendukung input mikrofon. Silakan ketik keluhan atau ketuk contoh cepat."
            onToast("Mikrofon tidak tersedia, gunakan teks atau contoh cepat.")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Ceritakan keluhan motor Honda Anda")
        }
        try {
            speechRecognizer.startListening(intent)
            isListening = true
            statusText = "Mendengarkan... Silakan bicara sekarang"
        } catch (_: Exception) {
            isListening = false
            statusText = "Gagal mengaktifkan mikrofon. Gunakan input teks di bawah."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeech()
        } else {
            statusText = "Izin mikrofon ditolak. Silakan ketik keluhan atau pilih contoh di bawah."
            onToast("Izin mikrofon diperlukan untuk suara.")
        }
    }

    fun toggleListening() {
        if (isListening) {
            speechRecognizer?.stopListening()
            isListening = false
            statusText = "Ketuk mikrofon untuk bicara lagi"
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) startSpeech() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (isListening) speechRecognizer?.stopListening()
            onStopSpeak()
            onDismiss()
        },
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(HondaRed, HondaRedDark)))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Asisten Suara Diagnosa",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Bahasa Indonesia • Offline Ready",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (isListening) speechRecognizer?.stopListening()
                            onStopSpeak()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("voice_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = Color.White
                        )
                    }
                }
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mic & Wave Visualizer Chamber
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = extras.subtleSurface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PulsingMicButton(
                            isListening = isListening,
                            onClick = ::toggleListening
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        VoiceWaveBars(isActive = isListening)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Editable Transcript Field
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Transkrip Keluhan (bisa diedit/diketik manual):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = transcript,
                        onValueChange = onTranscriptChange,
                        placeholder = {
                            Text(
                                text = "Contoh: Motor Vario 160 saya gredek pas angkatan awal...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_transcript_input"),
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = { onAnalyze(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("voice_analyze_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Analisis Keluhan Sekarang", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Quick Example Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "COBA CONTOH KELUHAN CEPAT:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HondaMasterData.voiceExamples.forEach { ex ->
                            Surface(
                                onClick = {
                                    onTranscriptChange(ex)
                                    onAnalyze(ex)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = extras.subtleSurface,
                                border = BorderStroke(1.dp, extras.cardBorder)
                            ) {
                                Text(
                                    text = "\"$ex\"",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Analysis Output Card
                AnimatedVisibility(visible = result != null) {
                    result?.let { r ->
                        val motorName = r.motor?.name ?: "Motor Honda (Umum)"
                        val ttsScript = buildString {
                            append("Hasil analisa untuk $motorName. ")
                            append("Kemungkinan masalah utama adalah ${r.symptom.title}, ")
                            append("dengan tingkat urgensi ${r.symptom.severity.label}. ")
                            append("Langkah cek mandiri: ${r.symptom.selfCheck.firstOrNull().orEmpty()}. ")
                            append("Penanganan bengkel AHASS: ${r.symptom.ahassAction.firstOrNull().orEmpty()}. ")
                            r.mil?.let {
                                append("Ditemukan kode MIL ${it.code}, yaitu gangguan pada ${it.name}.")
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = extras.criticalBg.copy(alpha = if (extras.isDark) 0.35f else 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = r.source.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = r.symptom.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Terdeteksi: $motorName",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SeverityBadge(r.symptom.severity)
                                }

                                r.mil?.let { mil ->
                                    TintedInfoBox(
                                        title = "Kode MIL ${mil.code} (${mil.name})",
                                        body = "${mil.impact}\nCek: ${mil.action}",
                                        icon = Icons.Rounded.Warning,
                                        backgroundColor = extras.warningBg,
                                        contentColor = extras.warningContent
                                    )
                                }

                                TintedInfoBox(
                                    title = "Cek Mandiri",
                                    body = r.symptom.selfCheck.joinToString(" "),
                                    icon = Icons.Rounded.Build,
                                    backgroundColor = extras.safeBg,
                                    contentColor = extras.safeContent
                                )

                                TintedInfoBox(
                                    title = "Penanganan Bengkel / AHASS",
                                    body = r.symptom.ahassAction.joinToString(" "),
                                    icon = Icons.Rounded.Storefront,
                                    backgroundColor = extras.infoBg,
                                    contentColor = extras.infoContent
                                )

                                // TTS Speak Button
                                Button(
                                    onClick = { if (isSpeaking) onStopSpeak() else onSpeak(ttsScript) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("voice_tts_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HondaRed,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isSpeaking) "Hentikan Suara" else "Dengarkan Penjelasan",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                // Secondary Actions Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (r.motor != null) {
                                        OutlinedButton(
                                            onClick = {
                                                onStopSpeak()
                                                onDismiss()
                                                onOpenMotor(r.motor.id, r.symptom.id)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Rounded.TwoWheeler, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Buka Motor", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    if (r.mil != null) {
                                        Button(
                                            onClick = {
                                                onStopSpeak()
                                                onDismiss()
                                                onCheckMil(r.mil.code)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusWarningBright,
                                                contentColor = Color(0xFF451A03)
                                            )
                                        ) {
                                            Icon(Icons.Rounded.GraphicEq, null, Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Cek MIL ${r.mil.code}", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                        }
                                    } else {
                                        Button(
                                            onClick = onSaveHistory,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusSafe,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text("Simpan Riwayat", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (r.mil != null) {
                                        Button(
                                            onClick = onSaveHistory,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusSafe,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text("Simpan Riwayat", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            val msg = BackupAndFormatHelper.buildWhatsAppVoiceReport(r)
                                            DeviceActions.openWhatsAppOrShare(context, "", msg)
                                            onToast("Laporan diagnosa disalin untuk WhatsApp!")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = WhatsAppGreen.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.45f))
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Rounded.Share,
                                                contentDescription = null,
                                                tint = extras.safeContent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Salin / Kirim WA",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = extras.safeContent,
                                                fontWeight = FontWeight.Bold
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

@Composable
private fun PulsingMicButton(
    isListening: Boolean,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "micPulse")
    val ringScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringScale"
    )
    val ringAlpha by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringAlpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(104.dp)
    ) {
        if (isListening) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .scale(ringScale)
                    .alpha(ringAlpha)
                    .background(HondaRed, CircleShape)
            )
        }
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = HondaRed,
            shadowElevation = 8.dp,
            border = BorderStroke(3.dp, Color.White),
            modifier = Modifier
                .size(76.dp)
                .testTag("voice_mic_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = if (isListening) "Hentikan mendengarkan" else "Mulai bicara",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
private fun VoiceWaveBars(isActive: Boolean) {
    val transition = rememberInfiniteTransition(label = "waveBars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(28.dp)
    ) {
        repeat(6) { idx ->
            val h = if (isActive) {
                val amp = abs(sin(phase + idx * 0.65f))
                (6f + amp * 20f).dp
            } else {
                6.dp
            }
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h)
                    .clip(CircleShape)
                    .background(if (isActive) HondaRed else MaterialTheme.colorScheme.outline)
            )
        }
    }
}
