package com.finora.app.data.repository

import com.finora.app.data.mapper.toApiString
import com.finora.app.data.mapper.toDomain
import com.finora.app.data.remote.FinoraApiService
import com.finora.app.data.remote.dto.AddTransactionRequestDto
import com.finora.app.data.remote.util.safeApiCall
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AddTransactionParams
import com.finora.app.domain.model.MonthLedgerData
import com.finora.app.domain.model.TransactionItem
import com.finora.app.domain.repository.LedgerRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LedgerRepositoryImpl @Inject constructor(
    private val apiService: FinoraApiService,
    private val json: Json,
) : LedgerRepository {

    override suspend fun getMonthLedger(accountId: String, monthKey: String): AppResult<MonthLedgerData> =
        safeApiCall(json) { apiService.getMonthLedger(accountId, monthKey).toDomain() }

    override suspend fun addTransaction(params: AddTransactionParams): AppResult<TransactionItem> =
        safeApiCall(json) {
            apiService.addTransaction(
                accountId = params.accountId,
                idempotencyKey = params.idempotencyKey,
                request = AddTransactionRequestDto(
                    date = params.date.toString(),
                    type = params.type.toApiString(),
                    amount = params.amount,
                    reason = params.reason,
                ),
            ).toDomain()
        }
}
