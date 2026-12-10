package com.finora.app.presentation.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.finora.app.domain.model.AccountType
import com.finora.app.domain.model.BootstrapConfig
import com.finora.app.domain.model.CreateAccountParams
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.model.TxType
import com.finora.app.domain.util.MoneyFormatter
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAccountSheet(
    bootstrapConfig: BootstrapConfig?,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onCreate: (CreateAccountParams) -> Unit,
) {
    val banks = bootstrapConfig?.banks.orEmpty()
    val currencies = bootstrapConfig?.currencies.orEmpty().ifEmpty {
        listOf(com.finora.app.domain.model.CurrencyOption("PKR", "Rs", "Pakistani Rupee"))
    }

    var bankName by remember { mutableStateOf(banks.firstOrNull()?.name.orEmpty()) }
    var accountType by remember { mutableStateOf(AccountType.SAVINGS) }
    var currencyCode by remember { mutableStateOf(currencies.first().code) }
    var openingText by remember { mutableStateOf("") }
    var savingsPlan by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("10.0") }
    var taxText by remember { mutableStateOf("15.0") }
    var disburseType by remember { mutableStateOf(DisburseType.MONTHLY) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Add Bank Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (banks.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    banks.forEach { bank ->
                        FilterChip(
                            selected = bankName == bank.name,
                            onClick = { bankName = bank.name },
                            label = { Text(bank.name) },
                        )
                    }
                }
            }
            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("Bank Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccountType.entries.forEach { type ->
                    FilterChip(
                        selected = accountType == type,
                        onClick = { accountType = type },
                        label = { Text(type.label) },
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                currencies.forEach { curr ->
                    FilterChip(
                        selected = currencyCode == curr.code,
                        onClick = { currencyCode = curr.code },
                        label = { Text(curr.code) },
                    )
                }
            }
            OutlinedTextField(
                value = openingText,
                onValueChange = { openingText = MoneyFormatter.filterDecimalInput(it) },
                label = { Text("Opening Balance ($currencyCode)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            if (accountType == AccountType.SAVINGS) {
                OutlinedTextField(
                    value = savingsPlan,
                    onValueChange = { savingsPlan = it },
                    label = { Text("Savings Plan (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = MoneyFormatter.filterDecimalInput(it, 2) },
                        label = { Text("Annual %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    OutlinedTextField(
                        value = taxText,
                        onValueChange = { taxText = MoneyFormatter.filterDecimalInput(it, 2) },
                        label = { Text("Tax %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DisburseType.entries.forEach { disburse ->
                        FilterChip(
                            selected = disburseType == disburse,
                            onClick = { disburseType = disburse },
                            label = { Text(disburse.label) },
                        )
                    }
                }
            }
            Button(
                onClick = {
                    val opening = openingText.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    val rate = rateText.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    val tax = taxText.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    onCreate(
                        CreateAccountParams(
                            bankName = bankName,
                            accountType = accountType,
                            currencyCode = currencyCode,
                            initialOpening = opening,
                            savingsPlan = savingsPlan,
                            annualRatePercent = if (accountType == AccountType.SAVINGS) rate else BigDecimal.ZERO,
                            taxRatePercent = if (accountType == AccountType.SAVINGS) tax else BigDecimal.ZERO,
                            disburseType = disburseType,
                        ),
                    )
                },
                enabled = !isSaving && bankName.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Save Account", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    initialType: TxType,
    currencyCode: String,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (TxType, BigDecimal, String) -> Unit,
) {
    var txType by remember { mutableStateOf(initialType) }
    var amountText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Record Transaction", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TxType.entries.forEach { type ->
                    FilterChip(
                        selected = txType == type,
                        onClick = { txType = type },
                        label = { Text(if (type == TxType.CREDIT) "Credit (+)" else "Debit (-)") },
                    )
                }
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = MoneyFormatter.filterDecimalInput(it) },
                label = { Text("Amount ($currencyCode)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Note / Reason") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Button(
                onClick = {
                    val amount = amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    onSave(txType, amount, reason)
                },
                enabled = !isSaving && (amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO) > BigDecimal.ZERO,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Submit Transaction", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
