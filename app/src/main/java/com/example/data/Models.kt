package com.example.data

enum class AppTab(val route: String) {
    DIAGNOSA("diagnosa"),
    MIL("mil"),
    SERVIS("servis"),
    RIWAYAT("riwayat")
}

enum class Severity(val label: String) {
    RINGAN("Ringan"),
    SEDANG("Sedang"),
    KRITIS("Kritis")
}

enum class ServiceStatus {
    OK,
    SOON,
    DUE
}

data class HondaModel(
    val id: String,
    val name: String,
    val aliases: List<String>,
    val category: String,
    val engine: String,
    val cooling: String,
    val transmission: String,
    val oilCap: String,
    val smartKey: Boolean,
    val iss: Boolean
)

data class Symptom(
    val id: String,
    val title: String,
    val category: String,
    val severity: Severity,
    val safetyWarning: String? = null,
    val applyTo: (HondaModel) -> Boolean,
    val keywords: List<String>,
    val causes: List<String>,
    val selfCheck: List<String>,
    val ahassAction: List<String>
)

data class MilCode(
    val code: Int,
    val name: String,
    val desc: String,
    val impact: String,
    val action: String
)

data class VoiceAnalysisResult(
    val source: String = "Parser NLP Offline",
    val transcript: String,
    val motor: HondaModel?,
    val symptom: Symptom,
    val secondarySymptoms: List<Symptom>,
    val mil: MilCode?
)

data class ComputedServiceItem(
    val key: String,
    val label: String,
    val remainingKm: Int,
    val progress: Float,
    val status: ServiceStatus
)
