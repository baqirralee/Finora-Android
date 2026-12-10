package com.finora.app.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class TransactionItem(
    val id: String,
    val date: LocalDate,
    val type: TxType,
    val amount: BigDecimal,
    val reason: String,
    val createdAtMillis: Long = 0L,
)

data class MonthLedgerData(
    val key: String,
    val label: String,
    val year: Int,
    val month: Int,
    val daysInMonth: Int,
    val initialOpening: BigDecimal,
    val transactions: List<TransactionItem> = emptyList(),
)

data class BankAccount(
    val id: String,
    val bankName: String,
    val accountType: AccountType,
    val currencyCode: String = "PKR",
    val savingsPlan: String = "",
    val annualRatePercent: BigDecimal = BigDecimal.ZERO,
    val taxRatePercent: BigDecimal = BigDecimal.ZERO,
    val disburseType: DisburseType = DisburseType.MONTHLY,
    val createdDate: LocalDate = LocalDate.now(),
    val months: Map<String, MonthLedgerData> = emptyMap(),
)

data class CreateAccountParams(
    val bankName: String,
    val accountType: AccountType,
    val currencyCode: String,
    val initialOpening: BigDecimal,
    val savingsPlan: String,
    val annualRatePercent: BigDecimal,
    val taxRatePercent: BigDecimal,
    val disburseType: DisburseType,
)

data class AddTransactionParams(
    val accountId: String,
    val date: LocalDate,
    val type: TxType,
    val amount: BigDecimal,
    val reason: String,
    val idempotencyKey: String,
)

data class DailyLedgerRow(
    val day: Int,
    val date: LocalDate,
    val formattedDate: String,
    val openingBalance: BigDecimal,
    val profit: BigDecimal,
    val savingsBalance: BigDecimal,
    val creditAmount: BigDecimal,
    val debitAmount: BigDecimal,
    val closingBalance: BigDecimal,
    val transactions: List<TransactionItem>,
)

data class MonthSummary(
    val rows: List<DailyLedgerRow>,
    val totalProfit: BigDecimal,
    val totalCredit: BigDecimal,
    val totalDebit: BigDecimal,
    val closingBalance: BigDecimal,
)
