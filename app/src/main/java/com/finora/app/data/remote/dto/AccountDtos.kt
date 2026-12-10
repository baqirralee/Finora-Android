package com.finora.app.data.remote.dto

import com.finora.app.data.remote.util.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class TransactionDto(
    val id: String,
    val date: String,
    val type: String,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    val reason: String,
    val createdAtMillis: Long = 0L,
)

@Serializable
data class MonthLedgerDto(
    val key: String,
    val label: String,
    val year: Int,
    val month: Int,
    val daysInMonth: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val initialOpening: BigDecimal,
    val transactions: List<TransactionDto> = emptyList(),
)

@Serializable
data class BankAccountDto(
    val id: String,
    val bankName: String,
    val accountType: String,
    val currencyCode: String = "PKR",
    val savingsPlan: String = "",
    @Serializable(with = BigDecimalSerializer::class)
    val annualRatePercent: BigDecimal = BigDecimal.ZERO,
    @Serializable(with = BigDecimalSerializer::class)
    val taxRatePercent: BigDecimal = BigDecimal.ZERO,
    val disburseType: String = "Monthly",
    val createdDate: String,
    val months: Map<String, MonthLedgerDto> = emptyMap(),
)

@Serializable
data class CreateAccountRequestDto(
    val bankName: String,
    val accountType: String,
    val currencyCode: String,
    @Serializable(with = BigDecimalSerializer::class)
    val initialOpening: BigDecimal,
    val savingsPlan: String,
    @Serializable(with = BigDecimalSerializer::class)
    val annualRatePercent: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val taxRatePercent: BigDecimal,
    val disburseType: String,
)

@Serializable
data class UpdateProfitConfigRequestDto(
    val savingsPlan: String,
    @Serializable(with = BigDecimalSerializer::class)
    val annualRatePercent: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val taxRatePercent: BigDecimal,
    val disburseType: String,
)

@Serializable
data class AddTransactionRequestDto(
    val date: String,
    val type: String,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    val reason: String,
)
