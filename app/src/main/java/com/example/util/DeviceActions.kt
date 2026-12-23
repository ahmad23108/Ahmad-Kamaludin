package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.R
import java.util.Locale
import java.util.UUID

class IndonesianTtsHelper(
    context: Context,
    private val onSpeakingChanged: (Boolean) -> Unit
) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingText: String? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("id", "ID"))
                tts?.setSpeechRate(0.98f)
                ready = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = onSpeakingChanged(true)
                    override fun onDone(utteranceId: String?) = onSpeakingChanged(false)
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = onSpeakingChanged(false)
                })
                pendingText?.let { text ->
                    pendingText = null
                    speakInternal(text)
                }
            }
        }
    }

    fun speak(text: String) {
        if (!ready) {
            pendingText = text
            tts?.setLanguage(Locale("id", "ID"))
            return
        }
        speakInternal(text)
    }

    private fun speakInternal(text: String) {
        tts?.stop()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        onSpeakingChanged(true)
    }

    fun stop() {
        pendingText = null
        tts?.stop()
        onSpeakingChanged(false)
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

object DeviceActions {
    private const val CHANNEL_ID = "motocek_service_reminders"

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun openWhatsAppOrShare(context: Context, phoneWa: String, message: String) {
        copyToClipboard(context, "MotoCek Honda", message)
        if (phoneWa.length >= 9) {
            val uri = Uri.parse("https://wa.me/$phoneWa?text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Fall back to share sheet
            }
        }
        shareText(context, "Kirim Laporan MotoCek Honda", message)
    }

    fun shareText(context: Context, chooserTitle: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        } catch (_: Exception) {
            Toast.makeText(context, "Tidak ada aplikasi berbagi yang tersedia.", Toast.LENGTH_SHORT).show()
        }
    }

    fun showServiceTestNotification(context: Context, dueCount: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Servis MotoCek",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi pengingat jadwal servis berkala motor Honda."
            }
            manager.createNotificationChannel(channel)
        }
        val body = if (dueCount > 0) {
            "Ada $dueCount motor yang sudah lewat jadwal servis. Segera cek tab Servis."
        } else {
            "Notifikasi pengingat servis MotoCek Honda aktif dan siap digunakan."
        }
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MotoCek Honda • Pengingat Servis")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(1001, notif)
        } catch (_: SecurityException) {
            // Handled via permission flow & toast in UI
        }
    }
}
