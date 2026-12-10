package com.finora.app.domain

import com.finora.app.domain.model.AccountType
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.model.MonthLedgerData
import com.finora.app.domain.service.ProfitCalculator
import com.finora.app.domain.util.MoneyFormatter.MAX_ACCOUNT_BALANCE
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ProfitCalculatorTest {

    private val calculator = ProfitCalculator()

    @Test
    fun computeMonthSummary_currentAccount_returnsZeroProfit() {
        val account = BankAccount(
            id = "acc-1",
            bankName = "Meezan Bank",
            accountType = AccountType.CURRENT,
            annualRatePercent = BigDecimal("15.00"),
            createdDate = LocalDate.of(2026, 12, 1),
            months = mapOf(
                "2026-12" to MonthLedgerData(
                    key = "2026-12",
                    label = "Dec 2026",
                    year = 2026,
                    month = 12,
                    daysInMonth = 31,
                    initialOpening = BigDecimal("100000.00"),
                ),
            ),
        )

        val summary = calculator.computeMonthSummary(account, "2026-12")

        assertEquals(BigDecimal("0.00"), summary.totalProfit)
        assertEquals(BigDecimal("100000.00"), summary.closingBalance)
    }

    @Test
    fun computeMonthSummary_savingsMonthlyDisbursement_appliesNetRateOnLastDay() {
        val account = BankAccount(
            id = "acc-2",
            bankName = "HBL",
            accountType = AccountType.SAVINGS,
            annualRatePercent = BigDecimal("12.00"),
            taxRatePercent = BigDecimal("15.00"),
            disburseType = DisburseType.MONTHLY,
            createdDate = LocalDate.of(2026, 12, 1),
            months = mapOf(
                "2026-12" to MonthLedgerData(
                    key = "2026-12",
                    label = "Dec 2026",
                    year = 2026,
                    month = 12,
                    daysInMonth = 31,
                    initialOpening = BigDecimal("100000.00"),
                ),
            ),
        )

        val summary = calculator.computeMonthSummary(account, "2026-12")

        // Effective annual = 12% * (1 - 0.15) = 10.2%; monthly = 100000 * 0.102 / 12 = 850.00
        assertEquals(BigDecimal("850.00"), summary.totalProfit)
        assertEquals(BigDecimal("100850.00"), summary.closingBalance)
    }

    @Test
    fun computeMonthSummary_savingsNearMaxCap_defersProfitWithoutExceedingCap() {
        val account = BankAccount(
            id = "acc-3",
            bankName = "Alfalah",
            accountType = AccountType.SAVINGS,
            annualRatePercent = BigDecimal("12.00"),
            taxRatePercent = BigDecimal.ZERO,
            disburseType = DisburseType.DAILY,
            createdDate = LocalDate.of(2026, 12, 1),
            months = mapOf(
                "2026-12" to MonthLedgerData(
                    key = "2026-12",
                    label = "Dec 2026",
                    year = 2026,
                    month = 12,
                    daysInMonth = 31,
                    initialOpening = MAX_ACCOUNT_BALANCE,
                ),
            ),
        )

        val summary = calculator.computeMonthSummary(account, "2026-12")

        assertEquals(BigDecimal("0.00"), summary.totalProfit)
        assertEquals(MAX_ACCOUNT_BALANCE, summary.closingBalance)
    }
}
