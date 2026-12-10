package com.finora.app.domain.model

import java.math.BigDecimal

data class BankOption(
    val code: String,
    val name: String,
    val defaultPlans: List<SavingsPlanOption> = emptyList(),
)

data class SavingsPlanOption(
    val name: String,
    val annualRatePercent: BigDecimal,
    val defaultTaxRatePercent: BigDecimal,
    val disburseType: DisburseType,
)

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val name: String,
)

data class BootstrapConfig(
    val banks: List<BankOption>,
    val currencies: List<CurrencyOption>,
)

data class SimulatorInput(
    val principal: BigDecimal,
    val annualRatePercent: BigDecimal,
    val taxRatePercent: BigDecimal,
    val months: Int,
    val disburseType: DisburseType,
)

data class SimulatorResult(
    val grossProfit: BigDecimal,
    val taxDeducted: BigDecimal,
    val netProfit: BigDecimal,
    val finalBalance: BigDecimal,
)
