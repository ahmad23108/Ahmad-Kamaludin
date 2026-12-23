package com.example.data

object VoiceNlpParser {
    private val milRegex = Regex("""(?:kedip(?:an)?|mil|kode|kuning)\s*(?:sebanyak\s*)?(\d{1,2})""")

    fun parseComplaint(text: String): VoiceAnalysisResult {
        val lower = text.lowercase()

        // 1. Detect Honda model
        val detectedMotor = HondaMasterData.models.firstOrNull { model ->
            model.aliases.any { alias -> lower.contains(alias) }
        }

        // 2. Detect MIL blink code
        val milMatch = milRegex.find(lower)
        val detectedMil = milMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { code ->
            HondaMasterData.milByCode(code)
        }

        // 3. Score matching symptoms
        val scored = HondaMasterData.symptoms.map { symptom ->
            var score = 0
            for (kw in symptom.keywords) {
                if (lower.contains(kw)) {
                    score += if (kw.contains(' ')) 3 else 2
                }
            }
            if (detectedMotor != null) {
                score += if (symptom.applyTo(detectedMotor)) 1 else -2
            }
            symptom to score
        }.filter { it.second > 1 }
            .sortedByDescending { it.second }

        val fallback = HondaMasterData.symptomById("mesin-brebet") ?: HondaMasterData.symptoms.first()
        val primary = scored.firstOrNull()?.first ?: fallback
        val secondary = scored.drop(1).take(2).map { it.first }

        return VoiceAnalysisResult(
            source = "Parser NLP Offline",
            transcript = text.trim(),
            motor = detectedMotor,
            symptom = primary,
            secondarySymptoms = secondary,
            mil = detectedMil
        )
    }
}
