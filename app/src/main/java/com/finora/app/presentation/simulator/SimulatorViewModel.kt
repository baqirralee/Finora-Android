package com.finora.app.presentation.simulator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.model.SimulatorInput
import com.finora.app.domain.model.SimulatorResult
import com.finora.app.domain.usecase.SimulateProfitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

data class SimulatorUiState(
    val isCalculating: Boolean = false,
    val result: SimulatorResult? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class SimulatorViewModel @Inject constructor(
    private val simulateProfitUseCase: SimulateProfitUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SimulatorUiState())
    val uiState: StateFlow<SimulatorUiState> = _uiState.asStateFlow()

    fun calculate(
        principal: BigDecimal,
        annualRatePercent: BigDecimal,
        taxRatePercent: BigDecimal,
        months: Int,
        disburseType: DisburseType,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCalculating = true, errorMessage = null) }
            val input = SimulatorInput(
                principal = principal,
                annualRatePercent = annualRatePercent,
                taxRatePercent = taxRatePercent,
                months = months,
                disburseType = disburseType,
            )
            when (val res = simulateProfitUseCase(input)) {
                is AppResult.Success -> _uiState.update { it.copy(isCalculating = false, result = res.data) }
                is AppResult.Error -> _uiState.update { it.copy(isCalculating = false, errorMessage = res.message) }
            }
        }
    }
}
