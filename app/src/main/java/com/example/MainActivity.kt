package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.HondaMasterData
import com.example.ui.MotoCekViewModel
import com.example.ui.components.BackupSheet
import com.example.ui.components.MotorDetailSheet
import com.example.ui.components.VoiceAssistantSheet
import com.example.ui.screens.DiagnosaScreen
import com.example.ui.screens.MilScreen
import com.example.ui.screens.RiwayatScreen
import com.example.ui.screens.ServisScreen
import com.example.ui.theme.HondaRed
import com.example.ui.theme.LocalMotoCekExtras
import com.example.ui.theme.MotoCekHondaTheme
import com.example.util.IndonesianTtsHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val vm: MotoCekViewModel = viewModel()
            val isDark by vm.isDarkTheme.collectAsStateWithLifecycle()

            MotoCekHondaTheme(darkTheme = isDark) {
                MotoCekApp(vm = vm, isDark = isDark)
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(AppTab.DIAGNOSA, R.string.tab_diagnosa, Icons.Rounded.Search, Icons.Outlined.Search),
    NavItemSpec(AppTab.MIL, R.string.tab_mil, Icons.Rounded.ElectricBolt, Icons.Outlined.ElectricBolt),
    NavItemSpec(AppTab.SERVIS, R.string.tab_servis, Icons.Rounded.Notifications, Icons.Outlined.Notifications),
    NavItemSpec(AppTab.RIWAYAT, R.string.tab_riwayat, Icons.Rounded.Description, Icons.Outlined.Description)
)

@Composable
private fun MotoCekApp(vm: MotoCekViewModel, isDark: Boolean) {
    val context = LocalContext.current
    val extras = LocalMotoCekExtras.current
    val snackbarHostState = remember { SnackbarHostState() }

    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val motorFilter by vm.motorFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val wizardMotorId by vm.wizardMotorId.collectAsStateWithLifecycle()
    val wizardCategory by vm.wizardCategory.collectAsStateWithLifecycle()
    val historyFilter by vm.historyFilter.collectAsStateWithLifecycle()
    val milLong by vm.milLong.collectAsStateWithLifecycle()
    val milShort by vm.milShort.collectAsStateWithLifecycle()
    val isMilLampOn by vm.isMilLampOn.collectAsStateWithLifecycle()
    val isSimulatingMil by vm.isSimulatingMil.collectAsStateWithLifecycle()
    val milStatusText by vm.milStatusText.collectAsStateWithLifecycle()
    val showVoiceSheet by vm.showVoiceSheet.collectAsStateWithLifecycle()
    val voiceTranscript by vm.voiceTranscript.collectAsStateWithLifecycle()
    val voiceResult by vm.voiceResult.collectAsStateWithLifecycle()
    val motorDetailRequest by vm.motorDetailRequest.collectAsStateWithLifecycle()
    val showBackupSheet by vm.showBackupSheet.collectAsStateWithLifecycle()
    val vehicles by vm.vehicles.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val dueCount by vm.dueVehicleCount.collectAsStateWithLifecycle()

    var isSpeaking by remember { mutableStateOf(false) }
    val ttsHelper = remember(context) {
        IndonesianTtsHelper(context) { speaking -> isSpeaking = speaking }
    }
    DisposableEffect(ttsHelper) {
        onDispose { ttsHelper.release() }
    }

    LaunchedEffect(Unit) {
        vm.toastMessage.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back navigation returns to Diagnosa tab from secondary tabs
    BackHandler(enabled = activeTab != AppTab.DIAGNOSA) {
        vm.selectTab(AppTab.DIAGNOSA)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.padding(top = 12.dp))
                    navItems.forEach { item ->
                        val selected = activeTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { vm.selectTab(item.tab) },
                            icon = {
                                NavIconWithBadge(
                                    icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                    showDot = item.tab == AppTab.SERVIS && dueCount > 0,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.navigationBars,
                topBar = {
                    MotoCekTopBar(
                        isDark = isDark,
                        onToggleTheme = vm::toggleDarkTheme,
                        onOpenBackup = vm::openBackupSheet
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            shadowElevation = 8.dp
                        ) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                navItems.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            NavIconWithBadge(
                                                icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                                showDot = item.tab == AppTab.SERVIS && dueCount > 0,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${item.tab.route}")
                                    )
                                }
                            }
                        }
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = vm::openVoiceSheet,
                        shape = CircleShape,
                        containerColor = HondaRed,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("fab_voice_assistant")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_assistant),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(16.dp),
                            containerColor = Color(0xFF0F172A),
                            contentColor = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentPadding = PaddingValues(
                        bottom = innerPadding.calculateBottomPadding()
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = innerPadding.calculateTopPadding())
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                    ) {
                        when (activeTab) {
                            AppTab.DIAGNOSA -> DiagnosaScreen(
                                motorFilter = motorFilter,
                                searchQuery = searchQuery,
                                wizardMotorId = wizardMotorId,
                                wizardCategory = wizardCategory,
                                onOpenVoice = vm::openVoiceSheet,
                                onMotorFilterChange = vm::setMotorFilter,
                                onSearchQueryChange = vm::setSearchQuery,
                                onWizardMotorChange = vm::setWizardMotor,
                                onWizardCategoryChange = vm::setWizardCategory,
                                onOpenMotorDetail = vm::openMotorDetail,
                                contentPadding = contentPadding
                            )

                            AppTab.MIL -> MilScreen(
                                milLong = milLong,
                                milShort = milShort,
                                isLampOn = isMilLampOn,
                                isSimulating = isSimulatingMil,
                                statusText = milStatusText,
                                onAdjustLong = vm::adjustMilLong,
                                onAdjustShort = vm::adjustMilShort,
                                onSimulate = vm::simulateMilBlink,
                                onStopSimulate = vm::stopMilSimulation,
                                onTestCode = vm::setMilAndSimulate,
                                contentPadding = contentPadding
                            )

                            AppTab.SERVIS -> ServisScreen(
                                vehicles = vehicles,
                                onAddVehicle = vm::addVehicle,
                                onUpdateKm = vm::updateVehicleKm,
                                onMarkServiced = vm::markVehicleServiced,
                                onDeleteVehicle = vm::deleteVehicle,
                                onResetDemo = vm::resetDemoVehicles,
                                onToast = vm::emitToast,
                                contentPadding = contentPadding
                            )

                            AppTab.RIWAYAT -> RiwayatScreen(
                                history = history,
                                historyFilter = historyFilter,
                                onFilterChange = vm::setHistoryFilter,
                                onAddHistory = vm::addHistoryEntry,
                                onDeleteHistory = vm::deleteHistoryEntry,
                                onOpenBackup = vm::openBackupSheet,
                                onToast = vm::emitToast,
                                contentPadding = contentPadding
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheets
    if (showVoiceSheet) {
        VoiceAssistantSheet(
            transcript = voiceTranscript,
            result = voiceResult,
            isSpeaking = isSpeaking,
            onTranscriptChange = vm::updateVoiceTranscript,
            onAnalyze = vm::analyzeVoiceTranscript,
            onSpeak = ttsHelper::speak,
            onStopSpeak = ttsHelper::stop,
            onOpenMotor = vm::openMotorDetail,
            onCheckMil = vm::setMilAndSimulate,
            onSaveHistory = vm::saveVoiceResultToHistory,
            onToast = vm::emitToast,
            onDismiss = vm::closeVoiceSheet
        )
    }

    motorDetailRequest?.let { req ->
        val model = HondaMasterData.modelById(req.motorId)
        MotorDetailSheet(
            model = model,
            initialSymptomId = req.initialSymptomId,
            onSpeak = ttsHelper::speak,
            onStopSpeak = ttsHelper::stop,
            onLogToHistory = vm::logSymptomToHistory,
            onDismiss = vm::closeMotorDetail
        )
    }

    if (showBackupSheet) {
        BackupSheet(
            vehicleCount = vehicles.size,
            historyCount = history.size,
            buildJson = vm::buildBackupJson,
            onImportJson = vm::importBackupJson,
            onToast = vm::emitToast,
            onDismiss = vm::closeBackupSheet
        )
    }
}

@Composable
private fun MotoCekTopBar(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenBackup: () -> Unit
) {
    val extras = LocalMotoCekExtras.current
    Surface(
        color = extras.headerBg,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.cd_toggle_theme),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenBackup,
                    modifier = Modifier.testTag("top_backup_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = stringResource(R.string.cd_backup_guide),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    showDot: Boolean,
    contentDescription: String
) {
    if (showDot) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = HondaRed,
                    modifier = Modifier.size(8.dp)
                )
            }
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    } else {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}
