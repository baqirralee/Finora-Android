package com.finora.app.domain.repository

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.SimulatorInput
import com.finora.app.domain.model.SimulatorResult

interface ConfigRepository {
    suspend fun getBootstrapConfig(forceRefresh: Boolean = false): AppResult<BootstrapConfig>
    suspend fun calculateSimulation(input: SimulatorInput): AppResult<SimulatorResult>
}
