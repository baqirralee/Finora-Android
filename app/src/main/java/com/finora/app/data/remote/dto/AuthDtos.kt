package com.finora.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProblemDetailsDto(
    val title: String? = null,
    val detail: String? = null,
    val status: Int? = null,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class SignUpRequestDto(
    val email: String,
    val password: String,
    val displayName: String,
)

@Serializable
data class GoogleAuthRequestDto(
    val idToken: String,
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String,
)

@Serializable
data class AuthTokensDto(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val displayName: String,
)
