package com.finora.app.domain.usecase

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.SimulatorInput
import com.finora.app.domain.model.SimulatorResult
import com.finora.app.domain.repository.ConfigRepository
import java.math.BigDecimal
import javax.inject.Inject

class GetBootstrapConfigUseCase @Inject constructor(
    private val configRepository: ConfigRepository,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): AppResult<BootstrapConfig> =
        configRepository.getBootstrapConfig(forceRefresh)
}

class SimulateProfitUseCase @Inject constructor(
    private val configRepository: ConfigRepository,
) {
    suspend operator fun invoke(input: SimulatorInput): AppResult<SimulatorResult> {
        if (input.principal <= BigDecimal.ZERO || input.months <= 0) {
            return AppResult.Error("Principal and duration must be positive.")
        }
        return configRepository.calculateSimulation(input)
    }
}
