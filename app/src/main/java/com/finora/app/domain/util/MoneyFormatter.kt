package com.finora.app.domain.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object MoneyFormatter {
    val MAX_ACCOUNT_BALANCE: BigDecimal = BigDecimal("999999999.99")
    private const val DEFAULT_MAX_INT_DIGITS = 9
    private const val MAX_DECIMAL_PLACES = 2

    fun filterDecimalInput(raw: String, maxIntegerDigits: Int = DEFAULT_MAX_INT_DIGITS): String {
        val sb = StringBuilder()
        var hasDot = false
        var intDigits = 0
        var decimals = 0
        for (ch in raw) {
            if (ch.isDigit()) {
                if (!hasDot && intDigits < maxIntegerDigits) {
                    sb.append(ch)
                    intDigits++
                } else if (hasDot && decimals < MAX_DECIMAL_PLACES) {
                    sb.append(ch)
                    decimals++
                }
            } else if (ch == '.' && !hasDot) {
                if (sb.isEmpty()) {
                    sb.append('0')
                    intDigits = 1
                }
                sb.append('.')
                hasDot = true
            }
        }
        return sb.toString()
    }

    fun formatCurrency(amount: BigDecimal, currency: String = "PKR"): String {
        val scaled = amount.setScale(MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)
        val df = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
        return "$currency ${df.format(scaled)}"
    }
}
