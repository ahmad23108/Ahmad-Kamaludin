package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

object BackupAndFormatHelper {
    private val idLocale = Locale("id", "ID")

    fun formatKm(km: Int): String =
        NumberFormat.getNumberInstance(idLocale).format(km) + " km"

    fun formatDateId(iso: String): String {
        if (iso.isBlank()) return "-"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d = parser.parse(iso) ?: return iso
            SimpleDateFormat("d MMM yyyy", idLocale).format(d)
        } catch (_: Exception) {
            iso
        }
    }

    fun computeServiceItems(vehicle: VehicleEntity): List<ComputedServiceItem> {
        val model = HondaMasterData.modelById(vehicle.modelId)
        val km = vehicle.currentKm
        val daysSince = try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(vehicle.lastServiceDate)
            if (parsed != null) {
                max(0L, (System.currentTimeMillis() - parsed.time) / 86_400_000L).toInt()
            } else 0
        } catch (_: Exception) {
            0
        }
        val daysInterval = max(1, vehicle.oilIntervalMonths) * 30
        val oilLast = if (vehicle.lastOilKm > 0 || vehicle.lastServiceKm == 0) vehicle.lastOilKm else vehicle.lastServiceKm
        val oilInterval = max(500, vehicle.oilIntervalKm)
        val oilRemKm = (oilLast + oilInterval) - km
        val oilStatus = when {
            oilRemKm <= 0 || daysInterval - daysSince <= 0 -> ServiceStatus.DUE
            oilRemKm <= 500 -> ServiceStatus.SOON
            else -> ServiceStatus.OK
        }

        val items = mutableListOf(
            ComputedServiceItem(
                key = "oil",
                label = "Oli Mesin (±${model.oilCap})",
                remainingKm = oilRemKm,
                progress = ((km - oilLast).toFloat() / oilInterval.toFloat()).coerceIn(0f, 1f),
                status = oilStatus
            )
        )

        if (model.category == "Matic") {
            val gRem = (vehicle.lastGardanKm + 8000) - km
            items += ComputedServiceItem(
                key = "gardan",
                label = "Oli Gardan (Matic)",
                remainingKm = gRem,
                progress = ((km - vehicle.lastGardanKm).toFloat() / 8000f).coerceIn(0f, 1f),
                status = when {
                    gRem <= 0 -> ServiceStatus.DUE
                    gRem <= 800 -> ServiceStatus.SOON
                    else -> ServiceStatus.OK
                }
            )
            val cRem = (vehicle.lastCvtCheckKm + 8000) - km
            items += ComputedServiceItem(
                key = "cvtCheck",
                label = "Cek CVT & V-Belt",
                remainingKm = cRem,
                progress = ((km - vehicle.lastCvtCheckKm).toFloat() / 8000f).coerceIn(0f, 1f),
                status = when {
                    cRem <= 0 -> ServiceStatus.DUE
                    cRem <= 800 -> ServiceStatus.SOON
                    else -> ServiceStatus.OK
                }
            )
        } else {
            val rLast = if (vehicle.lastChainKm > 0) vehicle.lastChainKm else max(0, km - 400)
            val rRem = (rLast + 1000) - km
            items += ComputedServiceItem(
                key = "chain",
                label = "Lumasi & Setel Rantai/Gir",
                remainingKm = rRem,
                progress = ((km - rLast).toFloat() / 1000f).coerceIn(0f, 1f),
                status = when {
                    rRem <= 0 -> ServiceStatus.DUE
                    rRem <= 200 -> ServiceStatus.SOON
                    else -> ServiceStatus.OK
                }
            )
        }

        if (model.cooling == "Cairan") {
            val colRem = (vehicle.lastCoolantKm + 12000) - km
            items += ComputedServiceItem(
                key = "coolant",
                label = "Air Radiator (Coolant)",
                remainingKm = colRem,
                progress = ((km - vehicle.lastCoolantKm).toFloat() / 12000f).coerceIn(0f, 1f),
                status = when {
                    colRem <= 0 -> ServiceStatus.DUE
                    colRem <= 1000 -> ServiceStatus.SOON
                    else -> ServiceStatus.OK
                }
            )
        }

        return items
    }

    fun overallStatus(items: List<ComputedServiceItem>): ServiceStatus = when {
        items.any { it.status == ServiceStatus.DUE } -> ServiceStatus.DUE
        items.any { it.status == ServiceStatus.SOON } -> ServiceStatus.SOON
        else -> ServiceStatus.OK
    }

    fun exportToJson(vehicles: List<VehicleEntity>, history: List<HistoryEntity>): String {
        val root = JSONObject()
        val vArr = JSONArray()
        vehicles.forEach { v ->
            val lastItems = JSONObject().apply {
                put("oil", v.lastOilKm)
                put("gardan", v.lastGardanKm)
                put("cvtCheck", v.lastCvtCheckKm)
                put("chain", v.lastChainKm)
                put("coolant", v.lastCoolantKm)
            }
            vArr.put(JSONObject().apply {
                put("id", v.id)
                put("owner", v.owner)
                put("phone", v.phone)
                put("modelId", v.modelId)
                put("plate", v.plate)
                put("currentKm", v.currentKm)
                put("lastServiceDate", v.lastServiceDate)
                put("lastServiceKm", v.lastServiceKm)
                put("oilIntervalKm", v.oilIntervalKm)
                put("oilIntervalMonths", v.oilIntervalMonths)
                put("lastItems", lastItems)
            })
        }

        val hArr = JSONArray()
        history.forEach { h ->
            hArr.put(JSONObject().apply {
                put("id", h.id)
                put("type", h.type)
                put("date", h.date)
                put("vehicleName", h.vehicleName)
                put("plate", h.plate)
                put("km", h.km)
                put("title", h.title)
                put("note", h.note)
            })
        }

        root.put("vehicles", vArr)
        root.put("history", hArr)
        return root.toString(2)
    }

    fun parseBackupJson(json: String): Pair<List<VehicleEntity>?, List<HistoryEntity>?> {
        val root = JSONObject(json)
        val now = System.currentTimeMillis()
        val vehicles = if (root.has("vehicles") && !root.isNull("vehicles")) {
            val arr = root.getJSONArray("vehicles")
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                val li = o.optJSONObject("lastItems")
                val fallbackKm = o.optInt("lastServiceKm", o.optInt("currentKm", 0))
                VehicleEntity(
                    id = o.optString("id", "veh-${now}-$idx"),
                    owner = o.optString("owner", "Konsumen"),
                    phone = o.optString("phone", ""),
                    modelId = o.optString("modelId", "beat"),
                    plate = o.optString("plate", "-"),
                    currentKm = o.optInt("currentKm", 0),
                    lastServiceDate = o.optString("lastServiceDate", DefaultSeedData.todayIso()),
                    lastServiceKm = fallbackKm,
                    oilIntervalKm = o.optInt("oilIntervalKm", 3000),
                    oilIntervalMonths = o.optInt("oilIntervalMonths", 3),
                    lastOilKm = li?.optInt("oil", fallbackKm) ?: fallbackKm,
                    lastGardanKm = li?.optInt("gardan", 0) ?: 0,
                    lastCvtCheckKm = li?.optInt("cvtCheck", 0) ?: 0,
                    lastChainKm = li?.optInt("chain", 0) ?: 0,
                    lastCoolantKm = li?.optInt("coolant", 0) ?: 0,
                    createdAt = now + (arr.length() - idx)
                )
            }
        } else null

        val history = if (root.has("history") && !root.isNull("history")) {
            val arr = root.getJSONArray("history")
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                HistoryEntity(
                    id = o.optString("id", "hist-${now}-$idx"),
                    type = o.optString("type", "Servis"),
                    date = o.optString("date", DefaultSeedData.todayIso()),
                    vehicleName = o.optString("vehicleName", "Motor Honda"),
                    plate = o.optString("plate", "-"),
                    km = o.optInt("km", 0),
                    title = o.optString("title", "Catatan"),
                    note = o.optString("note", "-"),
                    createdAt = now + (arr.length() - idx)
                )
            }
        } else null

        return vehicles to history
    }

    fun buildIcs(vehicle: VehicleEntity): String {
        val model = HondaMasterData.modelById(vehicle.modelId)
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 3) }
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(cal.time) + "T090000"
        return buildString {
            append("BEGIN:VCALENDAR\r\n")
            append("VERSION:2.0\r\n")
            append("PRODID:-//MotoCek Honda//ID\r\n")
            append("BEGIN:VEVENT\r\n")
            append("DTSTART:").append(stamp).append("\r\n")
            append("DTEND:").append(stamp).append("\r\n")
            append("SUMMARY:Servis Honda ").append(model.name).append(" (").append(vehicle.plate).append(")\r\n")
            append("DESCRIPTION:Pengingat servis MotoCek Honda untuk ").append(vehicle.owner)
                .append(" pada ").append(formatKm(vehicle.currentKm)).append(".\r\n")
            append("END:VEVENT\r\n")
            append("END:VCALENDAR")
        }
    }

    fun buildHistoryReport(history: List<HistoryEntity>): String {
        val header = "RIWAYAT MOTOCEK HONDA\n"
        val body = history.take(15).joinToString("\n") { h ->
            "- [${formatDateId(h.date)}] ${h.type}: ${h.title} (${h.vehicleName})"
        }
        return header + body.ifEmpty { "Belum ada catatan." }
    }

    fun buildWhatsAppServiceMessage(vehicle: VehicleEntity): String {
        val model = HondaMasterData.modelById(vehicle.modelId)
        return "Halo Kak ${vehicle.owner}, pengingat servis *MotoCek Honda* untuk *${model.name}* (${vehicle.plate}, ${formatKm(vehicle.currentKm)}). Yuk jadwalkan servis agar motor tetap prima!"
    }

    fun buildWhatsAppVoiceReport(result: VoiceAnalysisResult): String {
        val motorName = result.motor?.name ?: "Umum"
        val milPart = result.mil?.let { "\nKode MIL: ${it.code} (${it.name})" } ?: ""
        return "*Laporan Diagnosa Suara - MotoCek Honda*\nMotor: $motorName\nKeluhan: \"${result.transcript}\"\nDiagnosa: *${result.symptom.title}* (${result.symptom.severity.label})$milPart\nCek Mandiri: ${result.symptom.selfCheck.firstOrNull().orEmpty()}"
    }

    fun normalizePhoneToWa(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.startsWith("0")) "62" + digits.drop(1) else digits
    }

    fun todayFilenameStamp(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
