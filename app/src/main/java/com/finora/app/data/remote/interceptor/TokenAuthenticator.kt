package com.finora.app.data.remote.interceptor

import com.finora.app.data.local.SecureSessionStore
import com.finora.app.data.remote.FinoraAuthApi
import com.finora.app.data.remote.dto.RefreshTokenRequestDto
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionStore: SecureSessionStore,
    private val authApi: FinoraAuthApi,
) : Authenticator {

    private val refreshMutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= MAX_RETRY_COUNT) {
            return null
        }

        val failedToken = response.request.header(AUTHORIZATION_HEADER)
            ?.removePrefix(BEARER_PREFIX)
            ?.trim()

        return runBlocking {
            refreshMutex.withLock {
                val latestSession = sessionStore.currentSession()
                val currentToken = latestSession.accessToken

                val nextAccessToken = if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                    currentToken
                } else {
                    performRefresh(latestSession.refreshToken)
                }

                nextAccessToken?.let { token ->
                    response.request.newBuilder()
                        .header(AUTHORIZATION_HEADER, "$BEARER_PREFIX$token")
                        .build()
                }
            }
        }
    }

    private suspend fun performRefresh(refreshToken: String?): String? {
        if (refreshToken.isNullOrBlank()) {
            sessionStore.clearSession()
            return null
        }
        return try {
            val refreshed = authApi.refresh(RefreshTokenRequestDto(refreshToken))
            sessionStore.saveAuthTokens(
                accessToken = refreshed.accessToken,
                refreshToken = refreshed.refreshToken,
                userId = refreshed.userId,
                email = refreshed.email,
                displayName = refreshed.displayName,
            )
            refreshed.accessToken
        } catch (ex: HttpException) {
            Timber.w("Token refresh rejected (${ex.code()}); clearing session.")
            sessionStore.clearSession()
            null
        } catch (ex: IOException) {
            Timber.w(ex, "Token refresh network failure")
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        const val MAX_RETRY_COUNT = 2
        const val AUTHORIZATION_HEADER = "Authorization"
        const val BEARER_PREFIX = "Bearer "
    }
}
