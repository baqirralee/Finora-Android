package com.finora.app.presentation.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finora.app.core.network.NetworkMonitor
import com.finora.app.data.auth.GoogleCredentialHelper
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.usecase.ObserveSessionUseCase
import com.finora.app.domain.usecase.SignInUseCase
import com.finora.app.domain.usecase.SignInWithGoogleUseCase
import com.finora.app.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isOnline: Boolean = true,
    val isLoggedIn: Boolean = false,
    val hasSavedBiometricSession: Boolean = false,
    val loginError: String? = null,
    val signUpError: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val googleCredentialHelper: GoogleCredentialHelper,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val localState = MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> = combine(
        localState,
        observeSessionUseCase(),
        networkMonitor.isOnline,
    ) { state, session, online ->
        state.copy(
            isOnline = online,
            isLoggedIn = session != null,
            hasSavedBiometricSession = session?.biometricEnabled == true,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AuthUiState())

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            localState.update { it.copy(isLoading = true, loginError = null) }
            when (val result = signInUseCase(email, password)) {
                is AppResult.Success -> localState.update { it.copy(isLoading = false) }
                is AppResult.Error -> localState.update {
                    it.copy(isLoading = false, loginError = result.message)
                }
            }
        }
    }

    fun signUp(displayName: String, email: String, password: String) {
        viewModelScope.launch {
            localState.update { it.copy(isLoading = true, signUpError = null) }
            when (val result = signUpUseCase(email, password, displayName)) {
                is AppResult.Success -> localState.update { it.copy(isLoading = false) }
                is AppResult.Error -> localState.update {
                    it.copy(isLoading = false, signUpError = result.message)
                }
            }
        }
    }

    fun signInWithGoogle(activity: Activity, isSignUp: Boolean) {
        viewModelScope.launch {
            localState.update { it.copy(isLoading = true, loginError = null, signUpError = null) }
            when (val tokenResult = googleCredentialHelper.requestGoogleIdToken(activity)) {
                is AppResult.Success -> {
                    when (val authResult = signInWithGoogleUseCase(tokenResult.data)) {
                        is AppResult.Success -> localState.update { it.copy(isLoading = false) }
                        is AppResult.Error -> setError(authResult.message, isSignUp)
                    }
                }
                is AppResult.Error -> setError(tokenResult.message, isSignUp)
            }
        }
    }

    fun clearErrors() {
        localState.update { it.copy(loginError = null, signUpError = null) }
    }

    private fun setError(message: String, isSignUp: Boolean) {
        localState.update {
            if (isSignUp) {
                it.copy(isLoading = false, signUpError = message)
            } else {
                it.copy(isLoading = false, loginError = message)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
