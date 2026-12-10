package com.finora.app.data.remote

import com.finora.app.data.remote.dto.AuthTokensDto
import com.finora.app.data.remote.dto.GoogleAuthRequestDto
import com.finora.app.data.remote.dto.LoginRequestDto
import com.finora.app.data.remote.dto.RefreshTokenRequestDto
import com.finora.app.data.remote.dto.SignUpRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface FinoraAuthApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthTokensDto

    @POST("api/v1/auth/signup")
    suspend fun signUp(@Body request: SignUpRequestDto): AuthTokensDto

    @POST("api/v1/auth/google")
    suspend fun googleSignIn(@Body request: GoogleAuthRequestDto): AuthTokensDto

    @POST("api/v1/auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequestDto): AuthTokensDto
}
