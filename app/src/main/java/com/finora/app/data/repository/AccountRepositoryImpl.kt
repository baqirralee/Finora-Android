package com.finora.app.data.repository

import com.finora.app.data.mapper.toApiString
import com.finora.app.data.mapper.toDomain
import com.finora.app.data.remote.FinoraApiService
import com.finora.app.data.remote.dto.CreateAccountRequestDto
import com.finora.app.data.remote.dto.UpdateProfitConfigRequestDto
import com.finora.app.data.remote.util.safeApiCall
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.CreateAccountParams
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.repository.AccountRepository
import kotlinx.serialization.json.Json
import java.math.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val apiService: FinoraApiService,
    private val json: Json,
) : AccountRepository {

    override suspend fun getAccounts(): AppResult<List<BankAccount>> =
        safeApiCall(json) { apiService.getAccounts().map { it.toDomain() } }

    override suspend fun createAccount(params: CreateAccountParams): AppResult<BankAccount> =
        safeApiCall(json) {
            apiService.createAccount(
                CreateAccountRequestDto(
                    bankName = params.bankName,
                    accountType = params.accountType.toApiString(),
                    currencyCode = params.currencyCode,
                    initialOpening = params.initialOpening,
                    savingsPlan = params.savingsPlan,
                    annualRatePercent = params.annualRatePercent,
                    taxRatePercent = params.taxRatePercent,
                    disburseType = params.disburseType.toApiString(),
                ),
            ).toDomain()
        }

    override suspend fun updateProfitConfig(
        accountId: String,
        savingsPlan: String,
        annualRatePercent: BigDecimal,
        taxRatePercent: BigDecimal,
        disburseType: DisburseType,
    ): AppResult<BankAccount> = safeApiCall(json) {
        apiService.updateProfitConfig(
            accountId = accountId,
            request = UpdateProfitConfigRequestDto(
                savingsPlan = savingsPlan,
                annualRatePercent = annualRatePercent,
                taxRatePercent = taxRatePercent,
                disburseType = disburseType.toApiString(),
            ),
        ).toDomain()
    }

    override suspend fun deleteAccount(accountId: String): AppResult<Unit> =
        safeApiCall(json) { apiService.deleteAccount(accountId) }
}
