package com.finora.app.data.repository

import com.finora.app.data.local.SecureSessionStore
import com.finora.app.data.mapper.toApiString
import com.finora.app.data.mapper.toDomain
import com.finora.app.data.remote.FinoraConfigApi
import com.finora.app.data.remote.dto.BootstrapConfigDto
import com.finora.app.data.remote.dto.SimulatorRequestDto
import com.finora.app.data.remote.util.safeApiCall
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.SimulatorInput
import com.finora.app.domain.model.SimulatorResult
import com.finora.app.domain.repository.ConfigRepository
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfigRepositoryImpl @Inject constructor(
    private val configApi: FinoraConfigApi,
    private val sessionStore: SecureSessionStore,
    private val json: Json,
) : ConfigRepository {

    override suspend fun getBootstrapConfig(forceRefresh: Boolean): AppResult<BootstrapConfig> {
        if (!forceRefresh) {
            val cached = readCachedBootstrap()
            if (cached != null) return AppResult.Success(cached)
        }
        return when (val remote = safeApiCall(json) { configApi.getBootstrapConfig() }) {
            is AppResult.Success -> {
                sessionStore.saveBootstrapCache(json.encodeToString(remote.data))
                AppResult.Success(remote.data.toDomain())
            }
            is AppResult.Error -> {
                val fallback = readCachedBootstrap()
                if (fallback != null) AppResult.Success(fallback) else remote
            }
        }
    }

    override suspend fun calculateSimulation(input: SimulatorInput): AppResult<SimulatorResult> =
        safeApiCall(json) {
            configApi.calculateSimulation(
                SimulatorRequestDto(
                    principal = input.principal,
                    annualRatePercent = input.annualRatePercent,
                    taxRatePercent = input.taxRatePercent,
                    months = input.months,
                    disburseType = input.disburseType.toApiString(),
                ),
            ).toDomain()
        }

    private suspend fun readCachedBootstrap(): BootstrapConfig? {
        val raw = sessionStore.currentSession().cachedBootstrapJson ?: return null
        return try {
            json.decodeFromString<BootstrapConfigDto>(raw).toDomain()
        } catch (_: SerializationException) {
            null
        }
    }
}
