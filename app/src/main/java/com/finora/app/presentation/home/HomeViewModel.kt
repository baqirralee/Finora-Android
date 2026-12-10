package com.finora.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AddTransactionParams
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.CreateAccountParams
import com.finora.app.domain.model.MonthSummary
import com.finora.app.domain.model.TxType
import com.finora.app.domain.service.ActiveAccountHolder
import com.finora.app.domain.service.ProfitCalculator
import com.finora.app.domain.usecase.AddTransactionUseCase
import com.finora.app.domain.usecase.CreateAccountUseCase
import com.finora.app.domain.usecase.DeleteAccountUseCase
import com.finora.app.domain.usecase.GetAccountsUseCase
import com.finora.app.domain.usecase.GetBootstrapConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val accounts: List<BankAccount> = emptyList(),
    val activeAccount: BankAccount? = null,
    val activeMonthKey: String = "",
    val monthSummary: MonthSummary? = null,
    val availableBalance: BigDecimal = BigDecimal.ZERO,
    val bootstrapConfig: BootstrapConfig? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val activeAccountHolder: ActiveAccountHolder,
    private val getAccountsUseCase: GetAccountsUseCase,
    private val createAccountUseCase: CreateAccountUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val getBootstrapConfigUseCase: GetBootstrapConfigUseCase,
) : ViewModel() {

    private val calculator = ProfitCalculator()
    private val localState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = combine(
        localState,
        activeAccountHolder.selectedAccountId,
        activeAccountHolder.activeMonthKey,
    ) { state, selectedId, monthKey ->
        val active = state.accounts.firstOrNull { it.id == selectedId } ?: state.accounts.firstOrNull()
        val summary = active?.let { calculator.computeMonthSummary(it, monthKey) }
        val available = active?.let { calculator.currentAvailableBalance(it, monthKey) } ?: BigDecimal.ZERO
        state.copy(
            activeAccount = active,
            activeMonthKey = monthKey,
            monthSummary = summary,
            availableBalance = available,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HomeUiState())

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            localState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val configResult = getBootstrapConfigUseCase()) {
                is AppResult.Success -> localState.update { it.copy(bootstrapConfig = configResult.data) }
                is AppResult.Error -> Unit
            }
            when (val accountsResult = getAccountsUseCase()) {
                is AppResult.Success -> {
                    val list = accountsResult.data
                    if (activeAccountHolder.selectedAccountId.value == null && list.isNotEmpty()) {
                        activeAccountHolder.selectAccount(list.first().id)
                    }
                    localState.update { it.copy(isLoading = false, accounts = list) }
                }
                is AppResult.Error -> localState.update {
                    it.copy(isLoading = false, errorMessage = accountsResult.message)
                }
            }
        }
    }

    fun selectAccount(accountId: String) {
        activeAccountHolder.selectAccount(accountId)
    }

    fun createAccount(params: CreateAccountParams, onSuccess: () -> Unit) {
        viewModelScope.launch {
            localState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = createAccountUseCase(params)) {
                is AppResult.Success -> {
                    activeAccountHolder.selectAccount(result.data.id)
                    localState.update { it.copy(isSaving = false) }
                    refreshAll()
                    onSuccess()
                }
                is AppResult.Error -> localState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    fun addTransaction(
        accountId: String,
        type: TxType,
        amount: BigDecimal,
        reason: String,
        date: LocalDate = LocalDate.now(),
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isSaving = true, errorMessage = null) }
            val params = AddTransactionParams(
                accountId = accountId,
                date = date,
                type = type,
                amount = amount,
                reason = reason,
                idempotencyKey = UUID.randomUUID().toString(),
            )
            when (val result = addTransactionUseCase(params)) {
                is AppResult.Success -> {
                    localState.update { it.copy(isSaving = false) }
                    refreshAll()
                    onSuccess()
                }
                is AppResult.Error -> localState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    fun deleteAccount(accountId: String) {
        viewModelScope.launch {
            localState.update { it.copy(isSaving = true, errorMessage = null) }
            when (val result = deleteAccountUseCase(accountId)) {
                is AppResult.Success -> {
                    localState.update { it.copy(isSaving = false) }
                    refreshAll()
                }
                is AppResult.Error -> localState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    fun clearError() {
        localState.update { it.copy(errorMessage = null) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
