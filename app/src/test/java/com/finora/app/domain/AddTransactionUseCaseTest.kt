package com.finora.app.domain

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AddTransactionParams
import com.finora.app.domain.model.TransactionItem
import com.finora.app.domain.model.TxType
import com.finora.app.domain.repository.LedgerRepository
import com.finora.app.domain.usecase.AddTransactionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class AddTransactionUseCaseTest {

    private val ledgerRepository: LedgerRepository = mockk()
    private val useCase = AddTransactionUseCase(ledgerRepository)

    @Test
    fun invoke_nonPositiveAmount_returnsValidationErrorWithoutCallingRepo() = runTest {
        val result = useCase(
            AddTransactionParams(
                accountId = "acc-1",
                date = LocalDate.of(2026, 12, 10),
                type = TxType.CREDIT,
                amount = BigDecimal.ZERO,
                reason = "Deposit",
                idempotencyKey = "idem-0",
            ),
        )

        assertTrue(result is AppResult.Error)
        coVerify(exactly = 0) { ledgerRepository.addTransaction(any()) }
    }

    @Test
    fun invoke_validCredit_delegatesWithIdempotencyKey() = runTest {
        val expected = TransactionItem(
            id = "tx-1",
            date = LocalDate.of(2026, 12, 10),
            type = TxType.CREDIT,
            amount = BigDecimal("5000.00"),
            reason = "Salary",
        )
        val expectedParams = AddTransactionParams(
            accountId = "acc-1",
            date = LocalDate.of(2026, 12, 10),
            type = TxType.CREDIT,
            amount = BigDecimal("5000.00"),
            reason = "Salary",
            idempotencyKey = "idem-123",
        )
        coEvery { ledgerRepository.addTransaction(expectedParams) } returns AppResult.Success(expected)

        val result = useCase(expectedParams.copy(reason = "  Salary  "))

        assertEquals(AppResult.Success(expected), result)
    }
}
