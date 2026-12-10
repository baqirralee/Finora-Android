package com.finora.app.domain.common

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(
        val message: String,
        val code: String? = null,
        val httpStatus: Int? = null,
        val cause: Throwable? = null,
    ) : AppResult<Nothing>
}
