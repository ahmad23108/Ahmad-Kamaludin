package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.BackupAndFormatHelper
import com.example.data.ComputedServiceItem
import com.example.data.HondaMasterData
import com.example.data.ServiceStatus
import com.example.data.VehicleEntity
import com.example.ui.components.CompactTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MotoCekCard
import com.example.ui.components.ServiceStatusBadge
import com.example.ui.theme.HondaRed
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalMotoCekExtras
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusWarningBright
import com.example.ui.theme.WhatsAppGreen
import com.example.util.DeviceActions

@Composable
fun ServisScreen(
    vehicles: List<VehicleEntity>,
    onAddVehicle: (owner: String, phone: String, plate: String, modelId: String, currentKm: Int) -> Unit,
    onUpdateKm: (VehicleEntity, Int) -> Unit,
    onMarkServiced: (VehicleEntity) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onResetDemo: () -> Unit,
    onToast: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val extras = LocalMotoCekExtras.current

    var showAddDialog by remember { mutableStateOf(false) }
    var vehicleToUpdateKm by remember { mutableStateOf<VehicleEntity?>(null) }
    var vehicleToDelete by remember { mutableStateOf<VehicleEntity?>(null) }
    var pendingIcsVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    val computed = remember(vehicles) {
        vehicles.map { v ->
            val items = BackupAndFormatHelper.computeServiceItems(v)
            Triple(v, items, BackupAndFormatHelper.overallStatus(items))
        }
    }
    val okCount = computed.count { it.third == ServiceStatus.OK }
    val soonCount = computed.count { it.third == ServiceStatus.SOON }
    val dueCount = computed.count { it.third == ServiceStatus.DUE }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DeviceActions.showServiceTestNotification(context, dueCount)
            onToast("Notifikasi aktif!")
        } else {
            onToast("Notifikasi via pesan dalam aplikasi.")
        }
    }

    val saveIcsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/calendar")
    ) { uri ->
        val v = pendingIcsVehicle
        pendingIcsVehicle = null
        if (uri != null && v != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(BackupAndFormatHelper.buildIcs(v).toByteArray(Charsets.UTF_8))
                }
                onToast("File kalender .ics disimpan!")
            } catch (_: Exception) {
                onToast("Gagal menyimpan file kalender.")
            }
        }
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
        // Header & Summary Card
        item {
            MotoCekCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengingat Servis Konsumen",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Multi-motor otomatis sesuai tipe & sistem pendingin",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HondaRed,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_vehicle_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Motor", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 3 Summary Pills
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCountPill("Aman", okCount, extras.safeBg, extras.safeContent, Modifier.weight(1f))
                        SummaryCountPill("Segera", soonCount, extras.warningBg, extras.warningContent, Modifier.weight(1f))
                        SummaryCountPill("Terlambat", dueCount, extras.criticalBg, extras.criticalContent, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extras.cardBorder.copy(alpha = 0.7f))
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        DeviceActions.showServiceTestNotification(context, dueCount)
                                        onToast("Notifikasi uji dikirim!")
                                    } else {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    DeviceActions.showServiceTestNotification(context, dueCount)
                                    onToast("Notifikasi uji dikirim!")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = extras.subtleSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_notification_button")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = HondaRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Uji Notifikasi",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onResetDemo,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, extras.cardBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Reset Demo", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Vehicle Cards
        if (computed.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.TwoWheeler,
                    title = "Belum ada motor terdaftar",
                    subtitle = "Ketuk \"Tambah Motor\" untuk mulai memantau jadwal servis."
                )
            }
        } else {
            items(computed, key = { it.first.id }) { (vehicle, items, overall) ->
                VehicleReminderCard(
                    vehicle = vehicle,
                    items = items,
                    overall = overall,
                    onUpdateKm = { vehicleToUpdateKm = vehicle },
                    onMarkServiced = { onMarkServiced(vehicle) },
                    onSendWhatsApp = {
                        val msg = BackupAndFormatHelper.buildWhatsAppServiceMessage(vehicle)
                        val phone = BackupAndFormatHelper.normalizePhoneToWa(vehicle.phone)
                        DeviceActions.openWhatsAppOrShare(context, phone, msg)
                        onToast("Pesan pengingat WA disalin!")
                    },
                    onExportIcs = {
                        pendingIcsVehicle = vehicle
                        val safePlate = vehicle.plate.replace(Regex("\\s+"), "-")
                        saveIcsLauncher.launch("servis-$safePlate.ics")
                    },
                    onDelete = { vehicleToDelete = vehicle }
                )
            }
        }

        // Footer Note
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extras.subtleSurface,
                border = BorderStroke(1.dp, extras.cardBorder)
            ) {
                Text(
                    text = "Catatan: Jadwal servis di atas adalah acuan umum pemakaian harian. Sesuaikan dengan Buku Pedoman Pemilik Honda dan kondisi jalan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }

    // Add Vehicle Dialog
    if (showAddDialog) {
        AddVehicleDialog(
            onDismiss = { showAddDialog = false },
            onSave = { owner, phone, plate, modelId, km ->
                onAddVehicle(owner, phone, plate, modelId, km)
                showAddDialog = false
            }
        )
    }

    // Update KM Dialog
    vehicleToUpdateKm?.let { vehicle ->
        UpdateKmDialog(
            vehicle = vehicle,
            onDismiss = { vehicleToUpdateKm = null },
            onSave = { newKm ->
                onUpdateKm(vehicle, newKm)
                vehicleToUpdateKm = null
            }
        )
    }

    // Delete Confirmation Dialog
    vehicleToDelete?.let { vehicle ->
        AlertDialog(
            onDismissRequest = { vehicleToDelete = null },
            title = { Text("Hapus Motor?", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "Hapus data ${vehicle.owner} (${vehicle.plate}) dari daftar pengingat servis?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteVehicle(vehicle.id)
                        vehicleToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCritical, contentColor = Color.White)
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { vehicleToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SummaryCountPill(
    label: String,
    count: Int,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = fg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun VehicleReminderCard(
    vehicle: VehicleEntity,
    items: List<ComputedServiceItem>,
    overall: ServiceStatus,
    onUpdateKm: () -> Unit,
    onMarkServiced: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onExportIcs: () -> Unit,
    onDelete: () -> Unit
) {
    val extras = LocalMotoCekExtras.current
    val model = remember(vehicle.modelId) { HondaMasterData.modelById(vehicle.modelId) }

    MotoCekCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = vehicle.owner,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        CompactTag(
                            text = vehicle.plate,
                            backgroundColor = extras.subtleSurface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${model.name} • ${BackupAndFormatHelper.formatKm(vehicle.currentKm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ServiceStatusBadge(overall)
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_vehicle),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Progress Bars
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { item ->
                    val barColor = when (item.status) {
                        ServiceStatus.DUE -> StatusCritical
                        ServiceStatus.SOON -> StatusWarningBright
                        ServiceStatus.OK -> StatusSafe
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (item.remainingKm <= 0) {
                                    "Lewat ${BackupAndFormatHelper.formatKm(kotlin.math.abs(item.remainingKm))}"
                                } else {
                                    "Sisa ${BackupAndFormatHelper.formatKm(item.remainingKm)}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (item.status == ServiceStatus.DUE) extras.criticalContent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(extras.subtleSurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(item.progress)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = extras.cardBorder.copy(alpha = 0.7f))

            // 2x2 Action Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onUpdateKm,
                        shape = RoundedCornerShape(12.dp),
                        color = extras.subtleSurface,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Speed, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.width(6.dp))
                            Text("Update KM", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = onMarkServiced,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusSafe, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tandai Servis", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onSendWhatsApp,
                        shape = RoundedCornerShape(12.dp),
                        color = WhatsAppGreen.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Share, null, Modifier.size(16.dp), tint = extras.safeContent)
                            Spacer(Modifier.width(6.dp))
                            Text("Kirim WA", style = MaterialTheme.typography.labelMedium, color = extras.safeContent, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = onExportIcs,
                        shape = RoundedCornerShape(12.dp),
                        color = extras.infoBg,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(16.dp), tint = extras.infoContent)
                            Spacer(Modifier.width(6.dp))
                            Text("Alarm .ics", style = MaterialTheme.typography.labelMedium, color = extras.infoContent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddVehicleDialog(
    onDismiss: () -> Unit,
    onSave: (owner: String, phone: String, plate: String, modelId: String, km: Int) -> Unit
) {
    var owner by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var modelId by remember { mutableStateOf(HondaMasterData.models.first().id) }
    var kmText by remember { mutableStateOf("0") }
    var expanded by remember { mutableStateOf(false) }

    val selectedModel = HondaMasterData.modelById(modelId)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Motor Konsumen", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text("Nama Pemilik") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("No. WA") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = plate,
                        onValueChange = { plate = it.uppercase() },
                        label = { Text("Plat Nomor") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedModel.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Model Honda") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        HondaMasterData.models.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name) },
                                onClick = {
                                    modelId = m.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = kmText,
                    onValueChange = { kmText = it.filter(Char::isDigit) },
                    label = { Text("KM Saat Ini") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val km = kmText.toIntOrNull() ?: 0
                    onSave(owner, phone, plate, modelId, km)
                },
                enabled = owner.isNotBlank() && plate.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = HondaRed, contentColor = Color.White)
            ) { Text("Simpan Motor") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun UpdateKmDialog(
    vehicle: VehicleEntity,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var kmText by remember(vehicle.id) { mutableStateOf(vehicle.currentKm.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update KM (${vehicle.plate})", style = MaterialTheme.typography.titleMedium) },
        text = {
            OutlinedTextField(
                value = kmText,
                onValueChange = { kmText = it.filter(Char::isDigit) },
                label = { Text("Odometer Saat Ini (km)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(kmText.toIntOrNull() ?: vehicle.currentKm) },
                colors = ButtonDefaults.buttonColors(containerColor = HondaRed, contentColor = Color.White)
            ) { Text("Simpan KM") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
