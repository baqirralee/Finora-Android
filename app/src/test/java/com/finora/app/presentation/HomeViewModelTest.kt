package com.finora.app.presentation

import app.cash.turbine.test
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AccountType
import com.finora.app.domain.model.AddTransactionParams
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.TransactionItem
import com.finora.app.domain.model.TxType
import com.finora.app.domain.service.ActiveAccountHolder
import com.finora.app.domain.usecase.AddTransactionUseCase
import com.finora.app.domain.usecase.CreateAccountUseCase
import com.finora.app.domain.usecase.DeleteAccountUseCase
import com.finora.app.domain.usecase.GetAccountsUseCase
import com.finora.app.domain.usecase.GetBootstrapConfigUseCase
import com.finora.app.presentation.home.HomeViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val activeAccountHolder = ActiveAccountHolder()
    private val getAccountsUseCase: GetAccountsUseCase = mockk()
    private val createAccountUseCase: CreateAccountUseCase = mockk()
    private val deleteAccountUseCase: DeleteAccountUseCase = mockk()
    private val addTransactionUseCase: AddTransactionUseCase = mockk()
    private val getBootstrapConfigUseCase: GetBootstrapConfigUseCase = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { getBootstrapConfigUseCase() } returns AppResult.Success(
            BootstrapConfig(emptyList(), emptyList()),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_accountsReturned_selectsFirstAccountAutomatically() = runTest {
        val account = BankAccount(
            id = "acc-1",
            bankName = "Meezan Bank",
            accountType = AccountType.SAVINGS,
            createdDate = LocalDate.of(2026, 12, 1),
        )
        coEvery { getAccountsUseCase() } returns AppResult.Success(listOf(account))

        val viewModel = HomeViewModel(
            activeAccountHolder = activeAccountHolder,
            getAccountsUseCase = getAccountsUseCase,
            createAccountUseCase = createAccountUseCase,
            deleteAccountUseCase = deleteAccountUseCase,
            addTransactionUseCase = addTransactionUseCase,
            getBootstrapConfigUseCase = getBootstrapConfigUseCase,
        )

        viewModel.uiState.test {
            advanceUntilIdle()
            val latest = expectMostRecentItem()
            assertEquals("acc-1", latest.activeAccount?.id)
            assertEquals(1, latest.accounts.size)
        }
    }

    @Test
    fun addTransaction_validInput_generatesNonBlankIdempotencyKey() = runTest {
        coEvery { getAccountsUseCase() } returns AppResult.Success(emptyList())
        val paramsSlot = slot<AddTransactionParams>()
        coEvery { addTransactionUseCase(capture(paramsSlot)) } returns AppResult.Success(
            TransactionItem(
                id = "tx-1",
                date = LocalDate.of(2026, 12, 11),
                type = TxType.CREDIT,
                amount = BigDecimal("2500.00"),
                reason = "Bonus",
            ),
        )

        val viewModel = HomeViewModel(
            activeAccountHolder = activeAccountHolder,
            getAccountsUseCase = getAccountsUseCase,
            createAccountUseCase = createAccountUseCase,
            deleteAccountUseCase = deleteAccountUseCase,
            addTransactionUseCase = addTransactionUseCase,
            getBootstrapConfigUseCase = getBootstrapConfigUseCase,
        )
        advanceUntilIdle()

        var callbackInvoked = false
        viewModel.addTransaction(
            accountId = "acc-1",
            type = TxType.CREDIT,
            amount = BigDecimal("2500.00"),
            reason = "Bonus",
            onSuccess = { callbackInvoked = true },
        )
        advanceUntilIdle()

        assertTrue(callbackInvoked)
        assertTrue(paramsSlot.captured.idempotencyKey.isNotBlank())
        coVerify(exactly = 1) { addTransactionUseCase(any()) }
    }
}
