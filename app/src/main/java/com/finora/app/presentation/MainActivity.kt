package com.finora.app.presentation

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finora.app.BuildConfig
import com.finora.app.core.security.BiometricCryptoManager
import com.finora.app.presentation.auth.AuthScreen
import com.finora.app.presentation.auth.AuthViewModel
import com.finora.app.presentation.auth.FinoraSplashScreen
import com.finora.app.presentation.components.FinoraBrandIcon
import com.finora.app.presentation.components.FinoraOfflineBanner
import com.finora.app.presentation.home.HomeScreen
import com.finora.app.presentation.home.HomeViewModel
import com.finora.app.presentation.ledger.LedgerScreen
import com.finora.app.presentation.ledger.LedgerViewModel
import com.finora.app.presentation.reports.ReportsScreen
import com.finora.app.presentation.scheduler.SchedulerScreen
import com.finora.app.presentation.scheduler.SchedulerViewModel
import com.finora.app.presentation.settings.SettingsScreen
import com.finora.app.presentation.settings.SettingsUiState
import com.finora.app.presentation.settings.SettingsViewModel
import com.finora.app.presentation.simulator.SimulatorScreen
import com.finora.app.presentation.simulator.SimulatorViewModel
import com.finora.app.presentation.theme.FinoraTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

enum class MainTab(val label: String) {
    HOME("Home"),
    LEDGER("Ledger"),
    SCHEDULER("Scheduler"),
    REPORTS("Reports"),
    SETTINGS("Settings"),
}

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var biometricCryptoManager: BiometricCryptoManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!BuildConfig.DEBUG) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE,
            )
        }
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = hiltViewModel()
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                if (showSplash) {
                    delay(SPLASH_DELAY_MS)
                    showSplash = false
                }
            }

            FinoraTheme(config = settingsState.themeConfig) {
                Crossfade(targetState = showSplash, animationSpec = tween(CROSSFADE_MS), label = "RootFade") { splash ->
                    when {
                        splash -> FinoraSplashScreen()
                        !authState.isLoggedIn -> AuthScreen(
                            state = authState,
                            onSignIn = authViewModel::signIn,
                            onSignUp = authViewModel::signUp,
                            onGoogleSignIn = authViewModel::signInWithGoogle,
                            onClearErrors = authViewModel::clearErrors,
                        )
                        else -> MainShell(
                            isOnline = authState.isOnline,
                            biometricAvailable = biometricCryptoManager.isStrongBiometricAvailable(this),
                            settingsViewModel = settingsViewModel,
                            settingsState = settingsState,
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val SPLASH_DELAY_MS = 1_650L
        const val CROSSFADE_MS = 420
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(
    isOnline: Boolean,
    biometricAvailable: Boolean,
    settingsViewModel: SettingsViewModel,
    settingsState: SettingsUiState,
) {
    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var showSimulator by rememberSaveable { mutableStateOf(false) }

    val homeViewModel: HomeViewModel = hiltViewModel()
    val ledgerViewModel: LedgerViewModel = hiltViewModel()
    val schedulerViewModel: SchedulerViewModel = hiltViewModel()
    val simulatorViewModel: SimulatorViewModel = hiltViewModel()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (showSimulator) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showSimulator = false }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text("Profit Simulator", fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FinoraBrandIcon(size = 30.dp)
                            Text("Finora", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        MainTab.HOME -> Icons.Default.Home
                        MainTab.LEDGER -> Icons.AutoMirrored.Filled.ListAlt
                        MainTab.SCHEDULER -> Icons.Default.EventRepeat
                        MainTab.REPORTS -> Icons.Default.BarChart
                        MainTab.SETTINGS -> Icons.Default.Settings
                    }
                    NavigationBarItem(
                        selected = activeTab == tab && !showSimulator,
                        onClick = {
                            showSimulator = false
                            activeTab = tab
                        },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (!isOnline) {
                FinoraOfflineBanner(onRetry = homeViewModel::refreshAll)
            }
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                MainTabContent(
                    activeTab = activeTab,
                    showSimulator = showSimulator,
                    biometricAvailable = biometricAvailable,
                    homeViewModel = homeViewModel,
                    ledgerViewModel = ledgerViewModel,
                    schedulerViewModel = schedulerViewModel,
                    simulatorViewModel = simulatorViewModel,
                    settingsViewModel = settingsViewModel,
                    settingsState = settingsState,
                    onSelectTab = { activeTab = it },
                    onOpenSimulator = { showSimulator = true },
                )
            }
        }
    }
}

@Composable
private fun MainTabContent(
    activeTab: MainTab,
    showSimulator: Boolean,
    biometricAvailable: Boolean,
    homeViewModel: HomeViewModel,
    ledgerViewModel: LedgerViewModel,
    schedulerViewModel: SchedulerViewModel,
    simulatorViewModel: SimulatorViewModel,
    settingsViewModel: SettingsViewModel,
    settingsState: SettingsUiState,
    onSelectTab: (MainTab) -> Unit,
    onOpenSimulator: () -> Unit,
) {
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val ledgerState by ledgerViewModel.uiState.collectAsStateWithLifecycle()
    val schedulerState by schedulerViewModel.uiState.collectAsStateWithLifecycle()
    val simulatorState by simulatorViewModel.uiState.collectAsStateWithLifecycle()

    if (showSimulator) {
        SimulatorScreen(state = simulatorState, onCalculate = simulatorViewModel::calculate)
        return
    }
    when (activeTab) {
        MainTab.HOME -> HomeScreen(
            state = homeState,
            onSelectAccount = homeViewModel::selectAccount,
            onCreateAccount = homeViewModel::createAccount,
            onAddTransaction = { accId, type, amt, reason, done ->
                homeViewModel.addTransaction(accId, type, amt, reason, onSuccess = done)
            },
            onOpenLedger = { onSelectTab(MainTab.LEDGER) },
            onOpenSimulator = onOpenSimulator,
            onClearError = homeViewModel::clearError,
        )
        MainTab.LEDGER -> LedgerScreen(
            state = ledgerState,
            onGoHome = { onSelectTab(MainTab.HOME) },
        )
        MainTab.SCHEDULER -> SchedulerScreen(
            state = schedulerState,
            onCreateSchedule = schedulerViewModel::createSchedule,
            onToggleSchedule = schedulerViewModel::toggleSchedule,
            onDeleteSchedule = schedulerViewModel::deleteSchedule,
        )
        MainTab.REPORTS -> ReportsScreen(
            state = ledgerState,
            onGoHome = { onSelectTab(MainTab.HOME) },
        )
        MainTab.SETTINGS -> SettingsScreen(
            state = settingsState,
            biometricAvailable = biometricAvailable,
            onThemeModeChange = settingsViewModel::setThemeMode,
            onAccentChange = settingsViewModel::setAccent,
            onToggleBiometric = settingsViewModel::setBiometricEnabled,
            onSignOut = settingsViewModel::signOut,
        )
    }
}
