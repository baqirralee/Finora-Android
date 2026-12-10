package com.finora.app.data.mapper

import com.finora.app.data.local.EncryptedSessionPayload
import com.finora.app.data.remote.dto.BankAccountDto
import com.finora.app.data.remote.dto.BankOptionDto
import com.finora.app.data.remote.dto.BootstrapConfigDto
import com.finora.app.data.remote.dto.CurrencyOptionDto
import com.finora.app.data.remote.dto.MonthLedgerDto
import com.finora.app.data.remote.dto.SavingsPlanOptionDto
import com.finora.app.data.remote.dto.ScheduledPaymentDto
import com.finora.app.data.remote.dto.SimulatorResultDto
import com.finora.app.data.remote.dto.TransactionDto
import com.finora.app.domain.model.AccountType
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.BankOption
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.CurrencyOption
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.model.MonthLedgerData
import com.finora.app.domain.model.SavingsPlanOption
import com.finora.app.domain.model.ScheduleFrequency
import com.finora.app.domain.model.ScheduledPayment
import com.finora.app.domain.model.SimulatorResult
import com.finora.app.domain.model.TransactionItem
import com.finora.app.domain.model.TxType
import com.finora.app.domain.model.UserSession
import java.time.LocalDate

fun EncryptedSessionPayload.toDomainSession(): UserSession? =
    if (!userId.isNullOrBlank() && !accessToken.isNullOrBlank()) {
        UserSession(
            userId = userId,
            email = email.orEmpty(),
            displayName = displayName.orEmpty(),
            biometricEnabled = biometricEnabled,
        )
    } else {
        null
    }

fun BankAccountDto.toDomain(): BankAccount = BankAccount(
    id = id,
    bankName = bankName,
    accountType = accountType.toAccountType(),
    currencyCode = currencyCode,
    savingsPlan = savingsPlan,
    annualRatePercent = annualRatePercent,
    taxRatePercent = taxRatePercent,
    disburseType = disburseType.toDisburseType(),
    createdDate = LocalDate.parse(createdDate.take(DATE_PREFIX_LEN)),
    months = months.mapValues { (_, month) -> month.toDomain() },
)

fun MonthLedgerDto.toDomain(): MonthLedgerData = MonthLedgerData(
    key = key,
    label = label,
    year = year,
    month = month,
    daysInMonth = daysInMonth,
    initialOpening = initialOpening,
    transactions = transactions.map { it.toDomain() },
)

fun TransactionDto.toDomain(): TransactionItem = TransactionItem(
    id = id,
    date = LocalDate.parse(date.take(DATE_PREFIX_LEN)),
    type = type.toTxType(),
    amount = amount,
    reason = reason,
    createdAtMillis = createdAtMillis,
)

fun ScheduledPaymentDto.toDomain(): ScheduledPayment = ScheduledPayment(
    id = id,
    accountId = accountId,
    title = title,
    type = type.toTxType(),
    amount = amount,
    frequency = frequency.toScheduleFrequency(),
    nextDueDate = LocalDate.parse(nextDueDate.take(DATE_PREFIX_LEN)),
    isActive = isActive,
)

fun BootstrapConfigDto.toDomain(): BootstrapConfig = BootstrapConfig(
    banks = banks.map { it.toDomain() },
    currencies = currencies.map { it.toDomain() },
)

fun BankOptionDto.toDomain(): BankOption = BankOption(
    code = code,
    name = name,
    defaultPlans = defaultPlans.map { it.toDomain() },
)

fun SavingsPlanOptionDto.toDomain(): SavingsPlanOption = SavingsPlanOption(
    name = name,
    annualRatePercent = annualRatePercent,
    defaultTaxRatePercent = defaultTaxRatePercent,
    disburseType = disburseType.toDisburseType(),
)

fun CurrencyOptionDto.toDomain(): CurrencyOption = CurrencyOption(
    code = code,
    symbol = symbol,
    name = name,
)

fun SimulatorResultDto.toDomain(): SimulatorResult = SimulatorResult(
    grossProfit = grossProfit,
    taxDeducted = taxDeducted,
    netProfit = netProfit,
    finalBalance = finalBalance,
)

fun AccountType.toApiString(): String = when (this) {
    AccountType.CURRENT -> "Current"
    AccountType.SAVINGS -> "Savings"
}

fun DisburseType.toApiString(): String = when (this) {
    DisburseType.DAILY -> "Daily"
    DisburseType.MONTHLY -> "Monthly"
}

fun TxType.toApiString(): String = when (this) {
    TxType.CREDIT -> "Credit"
    TxType.DEBIT -> "Debit"
}

fun ScheduleFrequency.toApiString(): String = when (this) {
    ScheduleFrequency.ONE_TIME -> "OneTime"
    ScheduleFrequency.WEEKLY -> "Weekly"
    ScheduleFrequency.MONTHLY -> "Monthly"
}

private fun String.toAccountType(): AccountType =
    if (equals("Savings", ignoreCase = true)) AccountType.SAVINGS else AccountType.CURRENT

private fun String.toDisburseType(): DisburseType =
    if (equals("Daily", ignoreCase = true)) DisburseType.DAILY else DisburseType.MONTHLY

private fun String.toTxType(): TxType =
    if (equals("Debit", ignoreCase = true)) TxType.DEBIT else TxType.CREDIT

private fun String.toScheduleFrequency(): ScheduleFrequency = when {
    equals("Weekly", ignoreCase = true) -> ScheduleFrequency.WEEKLY
    equals("Monthly", ignoreCase = true) -> ScheduleFrequency.MONTHLY
    else -> ScheduleFrequency.ONE_TIME
}

private const val DATE_PREFIX_LEN = 10
