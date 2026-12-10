package com.finora.app.data.repository

import com.finora.app.data.mapper.toApiString
import com.finora.app.data.mapper.toDomain
import com.finora.app.data.remote.FinoraApiService
import com.finora.app.data.remote.dto.CreateScheduleRequestDto
import com.finora.app.data.remote.util.safeApiCall
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.CreateScheduleParams
import com.finora.app.domain.model.ScheduledPayment
import com.finora.app.domain.repository.ScheduleRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
    private val apiService: FinoraApiService,
    private val json: Json,
) : ScheduleRepository {

    override suspend fun getSchedules(): AppResult<List<ScheduledPayment>> =
        safeApiCall(json) { apiService.getSchedules().map { it.toDomain() } }

    override suspend fun createSchedule(params: CreateScheduleParams): AppResult<ScheduledPayment> =
        safeApiCall(json) {
            apiService.createSchedule(
                CreateScheduleRequestDto(
                    accountId = params.accountId,
                    title = params.title,
                    type = params.type.toApiString(),
                    amount = params.amount,
                    frequency = params.frequency.toApiString(),
                    nextDueDate = params.nextDueDate.toString(),
                ),
            ).toDomain()
        }

    override suspend fun toggleSchedule(scheduleId: String): AppResult<ScheduledPayment> =
        safeApiCall(json) { apiService.toggleSchedule(scheduleId).toDomain() }

    override suspend fun deleteSchedule(scheduleId: String): AppResult<Unit> =
        safeApiCall(json) { apiService.deleteSchedule(scheduleId) }
}
