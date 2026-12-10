package com.finora.app.domain.service

import com.finora.app.domain.model.AccountType
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.DailyLedgerRow
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.model.MonthLedgerData
import com.finora.app.domain.model.MonthSummary
import com.finora.app.domain.model.TxType
import com.finora.app.domain.util.MoneyFormatter.MAX_ACCOUNT_BALANCE
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class ProfitCalculator {

    private val ledgerDateFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.US)
    private val monthLabelFormatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)

    fun computeMonthSummary(account: BankAccount, monthKey: String): MonthSummary {
        val month = resolveMonthData(account, monthKey)
        val effectiveAnnual = computeEffectiveAnnualRate(account)
        val rows = mutableListOf<DailyLedgerRow>()

        var opening = month.initialOpening
        var pendingProfit = BigDecimal.ZERO
        var totalProfit = BigDecimal.ZERO
        var totalCredit = BigDecimal.ZERO
        var totalDebit = BigDecimal.ZERO

        for (day in 1..month.daysInMonth) {
            val date = LocalDate.of(month.year, month.month, day)
            opening = resolveDayOpening(date, account.createdDate, month.initialOpening, opening)

            val rawProfit = computeRawProfit(account, date, day, opening, effectiveAnnual)
            val (disbursedProfit, nextPending) = applyCapDeferral(
                account = account,
                date = date,
                opening = opening,
                pendingProfit = pendingProfit,
                rawProfit = rawProfit,
            )
            pendingProfit = nextPending

            val savingsBalance = opening + disbursedProfit
            val dayTxs = month.transactions.filter { it.date == date }
            val credit = dayTxs.filter { it.type == TxType.CREDIT }.fold(BigDecimal.ZERO) { acc, tx -> acc + tx.amount }
            val debit = dayTxs.filter { it.type == TxType.DEBIT }.fold(BigDecimal.ZERO) { acc, tx -> acc + tx.amount }
            val closing = if (date.isBefore(account.createdDate)) {
                BigDecimal.ZERO
            } else {
                (savingsBalance + credit - debit).setScale(MONEY_SCALE, RoundingMode.HALF_UP)
            }

            rows.add(
                DailyLedgerRow(
                    day = day,
                    date = date,
                    formattedDate = date.format(ledgerDateFormatter),
                    openingBalance = opening.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                    profit = disbursedProfit.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                    savingsBalance = savingsBalance.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                    creditAmount = credit.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                    debitAmount = debit.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                    closingBalance = closing,
                    transactions = dayTxs,
                ),
            )
            opening = closing
            totalProfit += disbursedProfit
            totalCredit += credit
            totalDebit += debit
        }

        return MonthSummary(
            rows = rows,
            totalProfit = totalProfit.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
            totalCredit = totalCredit.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
            totalDebit = totalDebit.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
            closingBalance = opening.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
        )
    }

    fun currentAvailableBalance(
        account: BankAccount,
        monthKey: String,
        today: LocalDate = LocalDate.now(),
    ): BigDecimal {
        val summary = computeMonthSummary(account, monthKey)
        return summary.rows.firstOrNull { it.date == today }?.closingBalance ?: summary.closingBalance
    }

    private fun resolveMonthData(account: BankAccount, monthKey: String): MonthLedgerData {
        val ym = runCatching { YearMonth.parse(monthKey) }.getOrElse { YearMonth.now() }
        return account.months[monthKey] ?: MonthLedgerData(
            key = monthKey,
            label = ym.format(monthLabelFormatter),
            year = ym.year,
            month = ym.monthValue,
            daysInMonth = ym.lengthOfMonth(),
            initialOpening = account.months.values.lastOrNull()?.initialOpening ?: BigDecimal.ZERO,
        )
    }

    private fun resolveDayOpening(
        date: LocalDate,
        createdDate: LocalDate,
        initialOpening: BigDecimal,
        previousClosing: BigDecimal,
    ): BigDecimal = when {
        date.isBefore(createdDate) -> BigDecimal.ZERO
        date == createdDate -> initialOpening
        else -> previousClosing
    }

    private fun computeEffectiveAnnualRate(account: BankAccount): BigDecimal {
        if (account.accountType == AccountType.CURRENT) return BigDecimal.ZERO
        val gross = account.annualRatePercent.divide(HUNDRED, RATE_SCALE, RoundingMode.HALF_UP)
        val taxRatio = account.taxRatePercent.divide(HUNDRED, RATE_SCALE, RoundingMode.HALF_UP)
        return gross.multiply(BigDecimal.ONE - taxRatio).setScale(RATE_SCALE, RoundingMode.HALF_UP)
    }

    private fun computeRawProfit(
        account: BankAccount,
        date: LocalDate,
        day: Int,
        opening: BigDecimal,
        effectiveAnnual: BigDecimal,
    ): BigDecimal = when {
        !date.isAfter(account.createdDate) -> BigDecimal.ZERO
        account.accountType == AccountType.CURRENT -> BigDecimal.ZERO
        account.disburseType == DisburseType.DAILY ->
            opening.multiply(effectiveAnnual).divide(DAYS_IN_YEAR, INTERNAL_SCALE, RoundingMode.HALF_UP)
        account.disburseType == DisburseType.MONTHLY && day == date.lengthOfMonth() ->
            opening.multiply(effectiveAnnual).divide(MONTHS_IN_YEAR, INTERNAL_SCALE, RoundingMode.HALF_UP)
        else -> BigDecimal.ZERO
    }

    private fun applyCapDeferral(
        account: BankAccount,
        date: LocalDate,
        opening: BigDecimal,
        pendingProfit: BigDecimal,
        rawProfit: BigDecimal,
    ): Pair<BigDecimal, BigDecimal> {
        if (account.accountType != AccountType.SAVINGS || !date.isAfter(account.createdDate)) {
            return BigDecimal.ZERO to pendingProfit
        }
        val combined = pendingProfit + rawProfit
        val capLimit = MAX_ACCOUNT_BALANCE + CAP_EPSILON
        return when {
            combined > BigDecimal.ZERO && opening + combined <= capLimit -> combined to BigDecimal.ZERO
            pendingProfit > BigDecimal.ZERO && opening + pendingProfit <= capLimit -> pendingProfit to rawProfit
            else -> BigDecimal.ZERO to (pendingProfit + rawProfit)
        }
    }

    private companion object {
        const val MONEY_SCALE = 2
        const val INTERNAL_SCALE = 6
        const val RATE_SCALE = 8
        val HUNDRED = BigDecimal("100")
        val DAYS_IN_YEAR = BigDecimal("365")
        val MONTHS_IN_YEAR = BigDecimal("12")
        val CAP_EPSILON = BigDecimal("0.0001")
    }
}
