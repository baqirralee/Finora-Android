package com.finora.app.domain.repository

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionFlow: Flow<UserSession?>
    suspend fun signInWithEmail(email: String, password: String): AppResult<UserSession>
    suspend fun signUpWithEmail(email: String, password: String, displayName: String): AppResult<UserSession>
    suspend fun signInWithGoogle(idToken: String): AppResult<UserSession>
    suspend fun setBiometricEnabled(enabled: Boolean): AppResult<Unit>
    suspend fun logout()
}
