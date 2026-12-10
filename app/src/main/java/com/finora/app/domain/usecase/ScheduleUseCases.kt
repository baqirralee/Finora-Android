package com.finora.app.domain.usecase

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.CreateScheduleParams
import com.finora.app.domain.model.ScheduledPayment
import com.finora.app.domain.repository.ScheduleRepository
import java.math.BigDecimal
import javax.inject.Inject

class GetSchedulesUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
) {
    suspend operator fun invoke(): AppResult<List<ScheduledPayment>> =
        scheduleRepository.getSchedules()
}

class CreateScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
) {
    suspend operator fun invoke(params: CreateScheduleParams): AppResult<ScheduledPayment> = when {
        params.title.isBlank() ->
            AppResult.Error("Schedule title is required.")
        params.amount <= BigDecimal.ZERO ->
            AppResult.Error("Amount must be greater than zero.")
        else -> scheduleRepository.createSchedule(params.copy(title = params.title.trim()))
    }
}

class ToggleScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
) {
    suspend operator fun invoke(scheduleId: String): AppResult<ScheduledPayment> =
        scheduleRepository.toggleSchedule(scheduleId)
}

class DeleteScheduleUseCase @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
) {
    suspend operator fun invoke(scheduleId: String): AppResult<Unit> =
        scheduleRepository.deleteSchedule(scheduleId)
}
