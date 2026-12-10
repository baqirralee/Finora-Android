package com.finora.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finora.app.domain.model.AppAccent
import com.finora.app.domain.model.AppThemeConfig
import com.finora.app.domain.model.ThemeMode
import com.finora.app.domain.model.UserSession
import com.finora.app.domain.repository.AuthRepository
import com.finora.app.domain.usecase.LogoutUseCase
import com.finora.app.domain.usecase.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val session: UserSession? = null,
    val themeConfig: AppThemeConfig = AppThemeConfig(),
    val biometricEnabled: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val authRepository: AuthRepository,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val themeState = MutableStateFlow(AppThemeConfig())

    val uiState: StateFlow<SettingsUiState> = combine(
        observeSessionUseCase(),
        themeState,
    ) { session, theme ->
        SettingsUiState(
            session = session,
            themeConfig = theme,
            biometricEnabled = session?.biometricEnabled == true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SettingsUiState())

    fun setThemeMode(mode: ThemeMode) {
        themeState.update { it.copy(themeMode = mode) }
    }

    fun setAccent(accent: AppAccent) {
        themeState.update { it.copy(accent = accent) }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            authRepository.setBiometricEnabled(enabled)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
