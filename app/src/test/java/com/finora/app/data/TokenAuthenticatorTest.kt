package com.finora.app.data

import com.finora.app.data.local.EncryptedSessionPayload
import com.finora.app.data.local.SecureSessionStore
import com.finora.app.data.remote.FinoraAuthApi
import com.finora.app.data.remote.dto.AuthTokensDto
import com.finora.app.data.remote.dto.RefreshTokenRequestDto
import com.finora.app.data.remote.interceptor.TokenAuthenticator
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response as RetrofitResponse

class TokenAuthenticatorTest {

    private val sessionStore: SecureSessionStore = mockk(relaxed = true)
    private val authApi: FinoraAuthApi = mockk()
    private val authenticator = TokenAuthenticator(sessionStore, authApi)

    @Test
    fun authenticate_validRefreshToken_rotatesTokensAndRetriesRequest() = runTest {
        coEvery { sessionStore.currentSession() } returns EncryptedSessionPayload(
            accessToken = "expired-jwt",
            refreshToken = "valid-refresh",
            userId = "u-1",
            email = "user@finora.app",
            displayName = "User",
        )
        coEvery { authApi.refresh(RefreshTokenRequestDto("valid-refresh")) } returns AuthTokensDto(
            accessToken = "new-jwt",
            refreshToken = "new-refresh",
            userId = "u-1",
            email = "user@finora.app",
            displayName = "User",
        )

        val retryRequest = authenticator.authenticate(null, unauthorizedResponse("expired-jwt"))

        assertEquals("Bearer new-jwt", retryRequest?.header("Authorization"))
        coVerify(exactly = 1) {
            sessionStore.saveAuthTokens("new-jwt", "new-refresh", "u-1", "user@finora.app", "User")
        }
    }

    @Test
    fun authenticate_refreshRejected_clearsSessionAndReturnsNull() = runTest {
        coEvery { sessionStore.currentSession() } returns EncryptedSessionPayload(
            accessToken = "expired-jwt",
            refreshToken = "reused-refresh",
        )
        val body = """{"title":"Unauthorized","status":401}"""
            .toResponseBody("application/problem+json".toMediaType())
        coEvery { authApi.refresh(any()) } throws HttpException(
            RetrofitResponse.error<AuthTokensDto>(HTTP_UNAUTHORIZED, body),
        )

        val retryRequest = authenticator.authenticate(null, unauthorizedResponse("expired-jwt"))

        assertNull(retryRequest)
        coVerify(exactly = 1) { sessionStore.clearSession() }
    }

    private fun unauthorizedResponse(token: String): Response {
        val request = Request.Builder()
            .url("https://finora-api.runasp.net/api/v1/accounts")
            .header("Authorization", "Bearer $token")
            .build()
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(HTTP_UNAUTHORIZED)
            .message("Unauthorized")
            .build()
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
    }
}
