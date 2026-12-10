package com.finora.app.data.remote

import com.finora.app.data.remote.dto.AddTransactionRequestDto
import com.finora.app.data.remote.dto.BankAccountDto
import com.finora.app.data.remote.dto.CreateAccountRequestDto
import com.finora.app.data.remote.dto.CreateScheduleRequestDto
import com.finora.app.data.remote.dto.MonthLedgerDto
import com.finora.app.data.remote.dto.ScheduledPaymentDto
import com.finora.app.data.remote.dto.TransactionDto
import com.finora.app.data.remote.dto.UpdateProfitConfigRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FinoraApiService {
    @GET("api/v1/accounts")
    suspend fun getAccounts(): List<BankAccountDto>

    @POST("api/v1/accounts")
    suspend fun createAccount(@Body request: CreateAccountRequestDto): BankAccountDto

    @PATCH("api/v1/accounts/{id}/profit-config")
    suspend fun updateProfitConfig(
        @Path("id") accountId: String,
        @Body request: UpdateProfitConfigRequestDto,
    ): BankAccountDto

    @DELETE("api/v1/accounts/{id}")
    suspend fun deleteAccount(@Path("id") accountId: String)

    @GET("api/v1/accounts/{accountId}/ledger")
    suspend fun getMonthLedger(
        @Path("accountId") accountId: String,
        @Query("month") monthKey: String,
    ): MonthLedgerDto

    @POST("api/v1/accounts/{accountId}/transactions")
    suspend fun addTransaction(
        @Path("accountId") accountId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: AddTransactionRequestDto,
    ): TransactionDto

    @GET("api/v1/schedules")
    suspend fun getSchedules(): List<ScheduledPaymentDto>

    @POST("api/v1/schedules")
    suspend fun createSchedule(@Body request: CreateScheduleRequestDto): ScheduledPaymentDto

    @PATCH("api/v1/schedules/{id}/toggle")
    suspend fun toggleSchedule(@Path("id") scheduleId: String): ScheduledPaymentDto

    @DELETE("api/v1/schedules/{id}")
    suspend fun deleteSchedule(@Path("id") scheduleId: String)
}
