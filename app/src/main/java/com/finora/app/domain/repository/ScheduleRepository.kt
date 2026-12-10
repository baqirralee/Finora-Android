package com.finora.app.domain.repository

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.CreateScheduleParams
import com.finora.app.domain.model.ScheduledPayment

interface ScheduleRepository {
    suspend fun getSchedules(): AppResult<List<ScheduledPayment>>
    suspend fun createSchedule(params: CreateScheduleParams): AppResult<ScheduledPayment>
    suspend fun toggleSchedule(scheduleId: String): AppResult<ScheduledPayment>
    suspend fun deleteSchedule(scheduleId: String): AppResult<Unit>
}
