package com.finora.app.data.remote

import com.finora.app.data.remote.dto.BootstrapConfigDto
import com.finora.app.data.remote.dto.SimulatorRequestDto
import com.finora.app.data.remote.dto.SimulatorResultDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface FinoraConfigApi {
    @GET("api/v1/config/bootstrap")
    suspend fun getBootstrapConfig(): BootstrapConfigDto

    @POST("api/v1/simulator/calculate")
    suspend fun calculateSimulation(@Body request: SimulatorRequestDto): SimulatorResultDto
}
