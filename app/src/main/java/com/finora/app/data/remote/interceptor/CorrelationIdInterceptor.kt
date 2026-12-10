package com.finora.app.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID
import javax.inject.Inject

class CorrelationIdInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val request = if (original.header(HEADER_NAME) != null) {
            original
        } else {
            original.newBuilder()
                .header(HEADER_NAME, UUID.randomUUID().toString())
                .build()
        }
        return chain.proceed(request)
    }

    private companion object {
        const val HEADER_NAME = "X-Correlation-ID"
    }
}
