package com.finora.app.domain.usecase

import com.finora.app.domain.common.AppResult
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.CreateAccountParams
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.repository.AccountRepository
import com.finora.app.domain.util.MoneyFormatter.MAX_ACCOUNT_BALANCE
import java.math.BigDecimal
import javax.inject.Inject

class GetAccountsUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(): AppResult<List<BankAccount>> = accountRepository.getAccounts()
}

class CreateAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(params: CreateAccountParams): AppResult<BankAccount> = when {
        params.bankName.isBlank() ->
            AppResult.Error("Bank name is required.")
        params.initialOpening < BigDecimal.ZERO || params.initialOpening > MAX_ACCOUNT_BALANCE ->
            AppResult.Error("Opening balance must be between 0 and $MAX_ACCOUNT_BALANCE.")
        else -> accountRepository.createAccount(
            params.copy(
                bankName = params.bankName.trim(),
                currencyCode = params.currencyCode.uppercase(),
                savingsPlan = params.savingsPlan.trim(),
            ),
        )
    }
}

class UpdateProfitConfigUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(
        accountId: String,
        savingsPlan: String,
        annualRatePercent: BigDecimal,
        taxRatePercent: BigDecimal,
        disburseType: DisburseType,
    ): AppResult<BankAccount> =
        if (annualRatePercent < BigDecimal.ZERO || taxRatePercent < BigDecimal.ZERO) {
            AppResult.Error("Rates cannot be negative.")
        } else {
            accountRepository.updateProfitConfig(
                accountId = accountId,
                savingsPlan = savingsPlan.trim(),
                annualRatePercent = annualRatePercent,
                taxRatePercent = taxRatePercent,
                disburseType = disburseType,
            )
        }
}

class DeleteAccountUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
) {
    suspend operator fun invoke(accountId: String): AppResult<Unit> =
        accountRepository.deleteAccount(accountId)
}
