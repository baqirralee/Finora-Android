package com.finora.app.core

import com.finora.app.core.logging.ReleaseSafetyTree
import com.finora.app.data.remote.interceptor.CorrelationIdInterceptor
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObservabilityTest {

    @Test
    fun sanitize_bearerAndEmail_redactsSensitiveValues() {
        val raw = "Failed for user@finora.app with Bearer eyJhbGciOiJIUzI1NiJ9.abc.xyz"

        val result = ReleaseSafetyTree.sanitize(raw)

        assertFalse(result.contains("user@finora.app"))
        assertFalse(result.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertTrue(result.contains("[REDACTED_EMAIL]"))
        assertTrue(result.contains("Bearer [REDACTED]"))
    }

    @Test
    fun intercept_missingCorrelationId_addsUuidHeader() {
        val interceptor = CorrelationIdInterceptor()
        val original = Request.Builder().url("https://finora-api.runasp.net/api/v1/accounts").build()
        val capturedRequest = slot<Request>()
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns original
        every { chain.proceed(capture(capturedRequest)) } answers {
            Response.Builder()
                .request(capturedRequest.captured)
                .protocol(Protocol.HTTP_1_1)
                .code(HTTP_OK)
                .message("OK")
                .build()
        }

        interceptor.intercept(chain)

        val header = capturedRequest.captured.header("X-Correlation-ID")
        assertTrue(!header.isNullOrBlank())
    }

    private companion object {
        const val HTTP_OK = 200
    }
}
