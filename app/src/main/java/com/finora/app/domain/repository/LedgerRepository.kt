package com.finora.app.domain.repository

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AddTransactionParams
import com.finora.app.domain.model.MonthLedgerData
import com.finora.app.domain.model.TransactionItem

interface LedgerRepository {
    suspend fun getMonthLedger(accountId: String, monthKey: String): AppResult<MonthLedgerData>
    suspend fun addTransaction(params: AddTransactionParams): AppResult<TransactionItem>
}
