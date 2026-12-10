package com.finora.app.domain.usecase

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AddTransactionParams
import com.finora.app.domain.model.MonthLedgerData
import com.finora.app.domain.model.TransactionItem
import com.finora.app.domain.repository.LedgerRepository
import com.finora.app.domain.util.MoneyFormatter.MAX_ACCOUNT_BALANCE
import java.math.BigDecimal
import javax.inject.Inject

class GetMonthLedgerUseCase @Inject constructor(
    private val ledgerRepository: LedgerRepository,
) {
    suspend operator fun invoke(accountId: String, monthKey: String): AppResult<MonthLedgerData> =
        ledgerRepository.getMonthLedger(accountId, monthKey)
}

class AddTransactionUseCase @Inject constructor(
    private val ledgerRepository: LedgerRepository,
) {
    suspend operator fun invoke(params: AddTransactionParams): AppResult<TransactionItem> = when {
        params.amount <= BigDecimal.ZERO ->
            AppResult.Error("Transaction amount must be greater than zero.")
        params.amount > MAX_ACCOUNT_BALANCE ->
            AppResult.Error("Transaction amount exceeds maximum allowed balance.")
        else -> ledgerRepository.addTransaction(
            params.copy(reason = params.reason.trim().ifBlank { params.type.name }),
        )
    }
}
