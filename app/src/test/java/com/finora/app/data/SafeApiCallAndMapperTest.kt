package com.finora.app.data

import com.finora.app.data.mapper.toDomain
import com.finora.app.data.remote.dto.BankAccountDto
import com.finora.app.data.remote.util.safeApiCall
import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.AccountType
import com.finora.app.domain.model.DisburseType
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.math.BigDecimal
import java.time.LocalDate

class SafeApiCallAndMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun safeApiCall_httpExceptionWithProblemDetails_extractsDetailMessage() = runTest {
        val body = """{"title":"Bad Request","detail":"Insufficient balance","status":400}"""
            .toResponseBody("application/problem+json".toMediaType())
        val httpException = HttpException(Response.error<Unit>(400, body))

        val result = safeApiCall<Unit>(json) { throw httpException }

        assertTrue(result is AppResult.Error)
        val error = result as AppResult.Error
        assertEquals("Insufficient balance", error.message)
        assertEquals(400, error.httpStatus)
    }

    @Test
    fun bankAccountDtoToDomain_validDto_mapsEnumsAndBigDecimalsAccurately() {
        val dto = BankAccountDto(
            id = "acc-99",
            bankName = "Meezan Bank",
            accountType = "Savings",
            currencyCode = "PKR",
            savingsPlan = "Islami Bachat",
            annualRatePercent = BigDecimal("11.50"),
            taxRatePercent = BigDecimal("15.00"),
            disburseType = "Daily",
            createdDate = "2026-12-01T00:00:00Z",
        )

        val domain = dto.toDomain()

        assertEquals(AccountType.SAVINGS, domain.accountType)
        assertEquals(DisburseType.DAILY, domain.disburseType)
        assertEquals(BigDecimal("11.50"), domain.annualRatePercent)
        assertEquals(LocalDate.of(2026, 12, 1), domain.createdDate)
    }
}
