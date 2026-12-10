package com.finora.app.domain.repository

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.CreateAccountParams
import com.finora.app.domain.model.DisburseType
import java.math.BigDecimal

interface AccountRepository {
    suspend fun getAccounts(): AppResult<List<BankAccount>>
    suspend fun createAccount(params: CreateAccountParams): AppResult<BankAccount>
    suspend fun updateProfitConfig(
        accountId: String,
        savingsPlan: String,
        annualRatePercent: BigDecimal,
        taxRatePercent: BigDecimal,
        disburseType: DisburseType,
    ): AppResult<BankAccount>

    suspend fun deleteAccount(accountId: String): AppResult<Unit>
}
