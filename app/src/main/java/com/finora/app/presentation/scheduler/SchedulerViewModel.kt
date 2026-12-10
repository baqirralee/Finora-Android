package com.finora.app.presentation.scheduler

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.CreateScheduleParams
import com.finora.app.domain.model.ScheduledPayment
import com.finora.app.domain.usecase.CreateScheduleUseCase
import com.finora.app.domain.usecase.DeleteScheduleUseCase
import com.finora.app.domain.usecase.GetAccountsUseCase
import com.finora.app.domain.usecase.GetSchedulesUseCase
import com.finora.app.domain.usecase.ToggleScheduleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SchedulerUiState(
    val isLoading: Boolean = false,
    val accounts: List<BankAccount> = emptyList(),
    val schedules: List<ScheduledPayment> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class SchedulerViewModel @Inject constructor(
    private val getAccountsUseCase: GetAccountsUseCase,
    private val getSchedulesUseCase: GetSchedulesUseCase,
    private val createScheduleUseCase: CreateScheduleUseCase,
    private val toggleScheduleUseCase: ToggleScheduleUseCase,
    private val deleteScheduleUseCase: DeleteScheduleUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SchedulerUiState())
    val uiState: StateFlow<SchedulerUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val accs = (getAccountsUseCase() as? AppResult.Success)?.data.orEmpty()
            when (val result = getSchedulesUseCase()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, accounts = accs, schedules = result.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, accounts = accs, errorMessage = result.message)
                }
            }
        }
    }

    fun createSchedule(params: CreateScheduleParams, onSuccess: () -> Unit) {
        viewModelScope.launch {
            when (val result = createScheduleUseCase(params)) {
                is AppResult.Success -> {
                    refresh()
                    onSuccess()
                }
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun toggleSchedule(scheduleId: String) {
        viewModelScope.launch {
            when (val result = toggleScheduleUseCase(scheduleId)) {
                is AppResult.Success -> refresh()
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun deleteSchedule(scheduleId: String) {
        viewModelScope.launch {
            when (val result = deleteScheduleUseCase(scheduleId)) {
                is AppResult.Success -> refresh()
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }
}
