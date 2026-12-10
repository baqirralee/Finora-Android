package com.finora.app.domain.usecase

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.UserSession
import com.finora.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<UserSession?> = authRepository.sessionFlow
}

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AppResult<UserSession> {
        val trimmedEmail = email.trim()
        return when {
            trimmedEmail.isBlank() || !trimmedEmail.contains("@") ->
                AppResult.Error("Please enter a valid email address.")
            password.length < MIN_PASSWORD_LENGTH ->
                AppResult.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
            else -> authRepository.signInWithEmail(trimmedEmail, password)
        }
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
    }
}

class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        displayName: String,
    ): AppResult<UserSession> {
        val trimmedEmail = email.trim()
        val trimmedName = displayName.trim()
        return when {
            trimmedName.isBlank() ->
                AppResult.Error("Display name is required.")
            trimmedEmail.isBlank() || !trimmedEmail.contains("@") ->
                AppResult.Error("Please enter a valid email address.")
            password.length < MIN_PASSWORD_LENGTH ->
                AppResult.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
            else -> authRepository.signUpWithEmail(trimmedEmail, password, trimmedName)
        }
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
    }
}

class SignInWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(idToken: String): AppResult<UserSession> =
        if (idToken.isBlank()) {
            AppResult.Error("Google ID token was empty.")
        } else {
            authRepository.signInWithGoogle(idToken)
        }
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() = authRepository.logout()
}
