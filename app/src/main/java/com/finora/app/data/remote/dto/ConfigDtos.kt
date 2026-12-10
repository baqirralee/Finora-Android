package com.finora.app.data.remote.dto

import com.finora.app.data.remote.util.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class SavingsPlanOptionDto(
    val name: String,
    @Serializable(with = BigDecimalSerializer::class)
    val annualRatePercent: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val defaultTaxRatePercent: BigDecimal,
    val disburseType: String,
)

@Serializable
data class BankOptionDto(
    val code: String,
    val name: String,
    val defaultPlans: List<SavingsPlanOptionDto> = emptyList(),
)

@Serializable
data class CurrencyOptionDto(
    val code: String,
    val symbol: String,
    val name: String,
)

@Serializable
data class BootstrapConfigDto(
    val banks: List<BankOptionDto> = emptyList(),
    val currencies: List<CurrencyOptionDto> = emptyList(),
)

@Serializable
data class SimulatorRequestDto(
    @Serializable(with = BigDecimalSerializer::class)
    val principal: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val annualRatePercent: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val taxRatePercent: BigDecimal,
    val months: Int,
    val disburseType: String,
)

@Serializable
data class SimulatorResultDto(
    @Serializable(with = BigDecimalSerializer::class)
    val grossProfit: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val taxDeducted: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val netProfit: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val finalBalance: BigDecimal,
)
