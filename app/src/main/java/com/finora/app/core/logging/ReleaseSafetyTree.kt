package com.finora.app.core.logging

import android.util.Log
import timber.log.Timber

class ReleaseSafetyTree : Timber.Tree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean =
        priority >= Log.WARN

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < Log.WARN) return
        val sanitized = sanitize(message)
        Log.println(priority, tag ?: DEFAULT_TAG, sanitized)
    }

    companion object {
        private const val DEFAULT_TAG = "Finora"
        private val BEARER_REGEX = Regex("Bearer\\s+[A-Za-z0-9\\-._~+/]+=*", RegexOption.IGNORE_CASE)
        private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

        fun sanitize(raw: String): String =
            raw.replace(BEARER_REGEX, "Bearer [REDACTED]")
                .replace(EMAIL_REGEX, "[REDACTED_EMAIL]")
    }
}
