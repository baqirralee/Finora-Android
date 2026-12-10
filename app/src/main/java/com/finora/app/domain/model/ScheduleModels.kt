package com.finora.app.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class ScheduledPayment(
    val id: String,
    val accountId: String,
    val title: String,
    val type: TxType,
    val amount: BigDecimal,
    val frequency: ScheduleFrequency,
    val nextDueDate: LocalDate,
    val isActive: Boolean = true,
)

data class CreateScheduleParams(
    val accountId: String,
    val title: String,
    val type: TxType,
    val amount: BigDecimal,
    val frequency: ScheduleFrequency,
    val nextDueDate: LocalDate,
)
