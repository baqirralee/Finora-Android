package com.finora.app.domain.model

data class UserSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val biometricEnabled: Boolean = false,
)

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val displayName: String,
)
