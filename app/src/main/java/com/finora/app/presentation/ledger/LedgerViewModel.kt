package com.finora.app.presentation.ledger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.MonthSummary
import com.finora.app.domain.service.ActiveAccountHolder
import com.finora.app.domain.service.ProfitCalculator
import com.finora.app.domain.usecase.GetAccountsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LedgerUiState(
    val isLoading: Boolean = false,
    val activeAccount: BankAccount? = null,
    val monthSummary: MonthSummary? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class LedgerViewModel @Inject constructor(
    private val activeAccountHolder: ActiveAccountHolder,
    private val getAccountsUseCase: GetAccountsUseCase,
) : ViewModel() {

    private val calculator = ProfitCalculator()
    private val accountsState = MutableStateFlow<List<BankAccount>>(emptyList())
    private val loadingState = MutableStateFlow(false)
    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LedgerUiState> = combine(
        accountsState,
        activeAccountHolder.selectedAccountId,
        activeAccountHolder.activeMonthKey,
        loadingState,
        errorState,
    ) { accounts, selectedId, monthKey, loading, error ->
        val active = accounts.firstOrNull { it.id == selectedId } ?: accounts.firstOrNull()
        val summary = active?.let { calculator.computeMonthSummary(it, monthKey) }
        LedgerUiState(
            isLoading = loading,
            activeAccount = active,
            monthSummary = summary,
            errorMessage = error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LedgerUiState())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            loadingState.update { true }
            when (val result = getAccountsUseCase()) {
                is AppResult.Success -> {
                    accountsState.update { result.data }
                    errorState.update { null }
                }
                is AppResult.Error -> errorState.update { result.message }
            }
            loadingState.update { false }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
