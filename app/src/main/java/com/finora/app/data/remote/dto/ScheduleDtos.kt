package com.finora.app.data.remote.dto

import com.finora.app.data.remote.util.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class ScheduledPaymentDto(
    val id: String,
    val accountId: String,
    val title: String,
    val type: String,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    val frequency: String,
    val nextDueDate: String,
    val isActive: Boolean = true,
)

@Serializable
data class CreateScheduleRequestDto(
    val accountId: String,
    val title: String,
    val type: String,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    val frequency: String,
    val nextDueDate: String,
)
