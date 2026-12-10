package com.finora.app.data.repository

import com.finora.app.data.local.SecureSessionStore
import com.finora.app.data.mapper.toDomainSession
import com.finora.app.data.remote.FinoraAuthApi
import com.finora.app.data.remote.dto.AuthTokensDto
import com.finora.app.data.remote.dto.GoogleAuthRequestDto
import com.finora.app.data.remote.dto.LoginRequestDto
import com.finora.app.data.remote.dto.SignUpRequestDto
import com.finora.app.data.remote.util.safeApiCall
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.UserSession
import com.finora.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: FinoraAuthApi,
    private val sessionStore: SecureSessionStore,
    private val json: Json,
) : AuthRepository {

    override val sessionFlow: Flow<UserSession?> =
        sessionStore.sessionFlow.map { it.toDomainSession() }

    override suspend fun signInWithEmail(email: String, password: String): AppResult<UserSession> =
        persistAuthCall { authApi.login(LoginRequestDto(email = email, password = password)) }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String,
    ): AppResult<UserSession> = persistAuthCall {
        authApi.signUp(SignUpRequestDto(email = email, password = password, displayName = displayName))
    }

    override suspend fun signInWithGoogle(idToken: String): AppResult<UserSession> =
        persistAuthCall { authApi.googleSignIn(GoogleAuthRequestDto(idToken = idToken)) }

    override suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit> {
        sessionStore.setBiometricEnabled(enabled)
        return AppResult.Success(Unit)
    }

    override suspend fun logout() {
        sessionStore.clearSession()
    }

    private suspend fun persistAuthCall(call: suspend () -> AuthTokensDto): AppResult<UserSession> =
        when (val result = safeApiCall(json, call)) {
            is AppResult.Success -> {
                val tokens = result.data
                sessionStore.saveAuthTokens(
                    accessToken = tokens.accessToken,
                    refreshToken = tokens.refreshToken,
                    userId = tokens.userId,
                    email = tokens.email,
                    displayName = tokens.displayName,
                )
                val biometric = sessionStore.currentSession().biometricEnabled
                AppResult.Success(
                    UserSession(
                        userId = tokens.userId,
                        email = tokens.email,
                        displayName = tokens.displayName,
                        biometricEnabled = biometric,
                    ),
                )
            }
            is AppResult.Error -> result
        }
}
