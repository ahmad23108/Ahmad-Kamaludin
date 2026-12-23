package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BackupAndFormatHelper
import com.example.data.DefaultSeedData
import com.example.data.HistoryEntity
import com.example.data.HondaMasterData
import com.example.data.HondaModel
import com.example.data.MotoCekDatabase
import com.example.data.MotoCekRepository
import com.example.data.ServiceStatus
import com.example.data.Symptom
import com.example.data.VehicleEntity
import com.example.data.VoiceAnalysisResult
import com.example.data.VoiceNlpParser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MotorDetailRequest(
    val motorId: String,
    val initialSymptomId: String? = null
)

class MotoCekViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("motocek_prefs", Context.MODE_PRIVATE)
    private val db = MotoCekDatabase.getInstance(application)
    private val repository = MotoCekRepository(db.vehicleDao(), db.historyDao())

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.DIAGNOSA)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _motorFilter = MutableStateFlow("Semua")
    val motorFilter: StateFlow<String> = _motorFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _wizardMotorId = MutableStateFlow<String?>(null)
    val wizardMotorId: StateFlow<String?> = _wizardMotorId.asStateFlow()

    private val _wizardCategory = MutableStateFlow<String?>(null)
    val wizardCategory: StateFlow<String?> = _wizardCategory.asStateFlow()

    private val _historyFilter = MutableStateFlow("Semua")
    val historyFilter: StateFlow<String> = _historyFilter.asStateFlow()

    private val _milLong = MutableStateFlow(1)
    val milLong: StateFlow<Int> = _milLong.asStateFlow()

    private val _milShort = MutableStateFlow(2)
    val milShort: StateFlow<Int> = _milShort.asStateFlow()

    private val _isMilLampOn = MutableStateFlow(false)
    val isMilLampOn: StateFlow<Boolean> = _isMilLampOn.asStateFlow()

    private val _isSimulatingMil = MutableStateFlow(false)
    val isSimulatingMil: StateFlow<Boolean> = _isSimulatingMil.asStateFlow()

    private val _milStatusText = MutableStateFlow("Siap")
    val milStatusText: StateFlow<String> = _milStatusText.asStateFlow()

    private var milJob: Job? = null

    private val _showVoiceSheet = MutableStateFlow(false)
    val showVoiceSheet: StateFlow<Boolean> = _showVoiceSheet.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    private val _voiceResult = MutableStateFlow<VoiceAnalysisResult?>(null)
    val voiceResult: StateFlow<VoiceAnalysisResult?> = _voiceResult.asStateFlow()

    private val _motorDetailRequest = MutableStateFlow<MotorDetailRequest?>(null)
    val motorDetailRequest: StateFlow<MotorDetailRequest?> = _motorDetailRequest.asStateFlow()

    private val _showBackupSheet = MutableStateFlow(false)
    val showBackupSheet: StateFlow<Boolean> = _showBackupSheet.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    val vehicles: StateFlow<List<VehicleEntity>> = repository.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dueVehicleCount: StateFlow<Int> = vehicles.map { list ->
        list.count { BackupAndFormatHelper.overallStatus(BackupAndFormatHelper.computeServiceItems(it)) == ServiceStatus.DUE }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    fun toggleDarkTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        prefs.edit().putBoolean("dark_mode", next).apply()
        emitToast(if (next) "Mode Gelap aktif" else "Mode Terang aktif")
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun setMotorFilter(filter: String) {
        _motorFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setWizardMotor(motorId: String?) {
        _wizardMotorId.value = motorId
    }

    fun setWizardCategory(category: String?) {
        _wizardCategory.value = category
    }

    fun setHistoryFilter(filter: String) {
        _historyFilter.value = filter
    }

    fun openMotorDetail(motorId: String, initialSymptomId: String? = null) {
        _motorDetailRequest.value = MotorDetailRequest(motorId, initialSymptomId)
    }

    fun closeMotorDetail() {
        _motorDetailRequest.value = null
    }

    fun openVoiceSheet() {
        _showVoiceSheet.value = true
    }

    fun closeVoiceSheet() {
        _showVoiceSheet.value = false
    }

    fun updateVoiceTranscript(text: String) {
        _voiceTranscript.value = text
    }

    fun analyzeVoiceTranscript(explicitText: String? = null) {
        val input = (explicitText ?: _voiceTranscript.value).trim()
        if (input.isBlank()) {
            emitToast("Silakan bicara atau ketik keluhan motor terlebih dahulu.")
            return
        }
        _voiceTranscript.value = input
        _voiceResult.value = VoiceNlpParser.parseComplaint(input)
    }

    fun saveVoiceResultToHistory() {
        val result = _voiceResult.value ?: return
        val motorName = result.motor?.name ?: "Motor Honda (Umum)"
        val milNote = result.mil?.let { "Kode MIL ${it.code} (${it.name}). " } ?: ""
        viewModelScope.launch {
            repository.saveHistory(
                HistoryEntity(
                    id = "hist-${System.currentTimeMillis()}",
                    type = "Diagnosa Suara",
                    date = DefaultSeedData.todayIso(),
                    vehicleName = motorName,
                    plate = "-",
                    km = 0,
                    title = result.symptom.title,
                    note = "Keluhan suara: \"${result.transcript}\". ${milNote}Cek: ${result.symptom.selfCheck.firstOrNull().orEmpty()}"
                )
            )
            emitToast("Diagnosa suara disimpan ke tab Riwayat!")
        }
    }

    fun logSymptomToHistory(motor: HondaModel, symptom: Symptom) {
        viewModelScope.launch {
            repository.saveHistory(
                HistoryEntity(
                    id = "hist-${System.currentTimeMillis()}",
                    type = "Diagnosa Kerusakan",
                    date = DefaultSeedData.todayIso(),
                    vehicleName = motor.name,
                    plate = "-",
                    km = 0,
                    title = symptom.title,
                    note = "Kategori: ${symptom.category} (${symptom.severity.label}). Cek awal: ${symptom.selfCheck.firstOrNull().orEmpty()}"
                )
            )
            _motorDetailRequest.value = null
            _activeTab.value = AppTab.RIWAYAT
            emitToast("Temuan dicatat ke Riwayat!")
        }
    }

    // MIL Simulator
    fun adjustMilLong(delta: Int) {
        if (_isSimulatingMil.value) return
        _milLong.value = (_milLong.value + delta).coerceIn(0, 6)
        _milStatusText.value = "Siap"
    }

    fun adjustMilShort(delta: Int) {
        if (_isSimulatingMil.value) return
        _milShort.value = (_milShort.value + delta).coerceIn(0, 9)
        _milStatusText.value = "Siap"
    }

    fun setMilAndSimulate(code: Int) {
        _milLong.value = (code / 10).coerceIn(0, 6)
        _milShort.value = (code % 10).coerceIn(0, 9)
        _activeTab.value = AppTab.MIL
        simulateMilBlink()
    }

    fun simulateMilBlink() {
        val longCount = _milLong.value
        val shortCount = _milShort.value
        if (longCount == 0 && shortCount == 0) {
            emitToast("Tambahkan kedipan panjang atau pendek terlebih dahulu.")
            return
        }
        milJob?.cancel()
        milJob = viewModelScope.launch {
            _isSimulatingMil.value = true
            _milStatusText.value = "Berkedip..."
            repeat(longCount) {
                _isMilLampOn.value = true
                delay(1050)
                _isMilLampOn.value = false
                delay(320)
            }
            repeat(shortCount) {
                _isMilLampOn.value = true
                delay(280)
                _isMilLampOn.value = false
                delay(280)
            }
            _milStatusText.value = "Selesai"
            _isSimulatingMil.value = false
        }
    }

    fun stopMilSimulation() {
        milJob?.cancel()
        _isMilLampOn.value = false
        _isSimulatingMil.value = false
        _milStatusText.value = "Siap"
    }

    // Service Vehicle CRUD
    fun addVehicle(owner: String, phone: String, plate: String, modelId: String, currentKm: Int) {
        viewModelScope.launch {
            repository.saveVehicle(
                VehicleEntity(
                    id = "veh-${System.currentTimeMillis()}",
                    owner = owner.trim(),
                    phone = phone.trim(),
                    plate = plate.trim().uppercase(),
                    modelId = modelId,
                    currentKm = currentKm.coerceAtLeast(0),
                    lastServiceDate = DefaultSeedData.todayIso(),
                    lastServiceKm = currentKm.coerceAtLeast(0),
                    oilIntervalKm = 3000,
                    oilIntervalMonths = 3,
                    lastOilKm = currentKm.coerceAtLeast(0),
                    lastGardanKm = currentKm.coerceAtLeast(0),
                    lastCvtCheckKm = currentKm.coerceAtLeast(0),
                    lastChainKm = currentKm.coerceAtLeast(0),
                    lastCoolantKm = currentKm.coerceAtLeast(0)
                )
            )
            emitToast("Motor ditambahkan!")
        }
    }

    fun updateVehicleKm(vehicle: VehicleEntity, newKm: Int) {
        viewModelScope.launch {
            repository.saveVehicle(vehicle.copy(currentKm = newKm.coerceAtLeast(0)))
            emitToast("Odometer diperbarui!")
        }
    }

    fun markVehicleServiced(vehicle: VehicleEntity) {
        val model = HondaMasterData.modelById(vehicle.modelId)
        val today = DefaultSeedData.todayIso()
        val km = vehicle.currentKm
        viewModelScope.launch {
            repository.saveVehicle(
                vehicle.copy(
                    lastServiceDate = today,
                    lastServiceKm = km,
                    lastOilKm = km,
                    lastGardanKm = km,
                    lastCvtCheckKm = km,
                    lastChainKm = km,
                    lastCoolantKm = km
                )
            )
            repository.saveHistory(
                HistoryEntity(
                    id = "hist-${System.currentTimeMillis()}",
                    type = "Servis",
                    date = today,
                    vehicleName = "${vehicle.owner} - ${model.name}",
                    plate = vehicle.plate,
                    km = km,
                    title = "Servis Rutin Selesai",
                    note = "Seluruh jadwal komponen direset pada ${BackupAndFormatHelper.formatKm(km)}."
                )
            )
            emitToast("Servis dicatat ke Riwayat!")
        }
    }

    fun deleteVehicle(id: String) {
        viewModelScope.launch {
            repository.deleteVehicle(id)
            emitToast("Data motor dihapus.")
        }
    }

    fun resetDemoVehicles() {
        viewModelScope.launch {
            repository.resetDemoVehicles()
            emitToast("Data demo dikembalikan!")
        }
    }

    // History CRUD
    fun addHistoryEntry(type: String, vehicleName: String, title: String, note: String) {
        viewModelScope.launch {
            repository.saveHistory(
                HistoryEntity(
                    id = "hist-${System.currentTimeMillis()}",
                    type = type,
                    date = DefaultSeedData.todayIso(),
                    vehicleName = vehicleName.trim(),
                    plate = "-",
                    km = 0,
                    title = title.trim(),
                    note = note.trim().ifEmpty { "-" }
                )
            )
            emitToast("Catatan disimpan!")
        }
    }

    fun deleteHistoryEntry(id: String) {
        viewModelScope.launch {
            repository.deleteHistory(id)
            emitToast("Catatan dihapus.")
        }
    }

    // Backup Sheet
    fun openBackupSheet() {
        _showBackupSheet.value = true
    }

    fun closeBackupSheet() {
        _showBackupSheet.value = false
    }

    fun buildBackupJson(): String =
        BackupAndFormatHelper.exportToJson(vehicles.value, history.value)

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            try {
                val (parsedVehicles, parsedHistory) = BackupAndFormatHelper.parseBackupJson(rawJson)
                repository.replaceAllData(parsedVehicles, parsedHistory)
                _showBackupSheet.value = false
                emitToast("Data dipulihkan!")
            } catch (_: Exception) {
                emitToast("File JSON tidak valid.")
            }
        }
    }

    fun emitToast(message: String) {
        _toastMessage.tryEmit(message)
    }

    override fun onCleared() {
        milJob?.cancel()
        super.onCleared()
    }
}
