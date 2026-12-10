package com.finora.app.data.remote.util

import com.finora.app.data.remote.dto.ProblemDetailsDto
import com.finora.app.domain.common.AppResult
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException

suspend fun <T> safeApiCall(
    json: Json,
    block: suspend () -> T,
): AppResult<T> = try {
    AppResult.Success(block())
} catch (ex: HttpException) {
    val rawBody = ex.response()?.errorBody()?.string()
    val problem = parseProblemDetails(json, rawBody)
    val message = problem?.detail ?: problem?.title ?: "Request failed (${ex.code()})."
    Timber.w("HTTP ${ex.code()} error: $message")
    AppResult.Error(message = message, httpStatus = ex.code(), cause = ex)
} catch (ex: IOException) {
    Timber.w(ex, "Network I/O failure")
    AppResult.Error(message = "Network unavailable. Please check your connection.", cause = ex)
} catch (ex: SerializationException) {
    Timber.e(ex, "Response parsing failure")
    AppResult.Error(message = "Unexpected response from server.", cause = ex)
}

private fun parseProblemDetails(json: Json, rawBody: String?): ProblemDetailsDto? {
    if (rawBody.isNullOrBlank()) return null
    return try {
        json.decodeFromString<ProblemDetailsDto>(rawBody)
    } catch (_: SerializationException) {
        null
    }
}
