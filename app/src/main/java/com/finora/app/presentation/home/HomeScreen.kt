package com.finora.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.finora.app.domain.model.BankAccount
import com.finora.app.domain.model.CreateAccountParams
import com.finora.app.domain.model.MonthSummary
import com.finora.app.domain.model.TxType
import com.finora.app.domain.util.MoneyFormatter
import java.math.BigDecimal

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSelectAccount: (String) -> Unit,
    onCreateAccount: (CreateAccountParams, () -> Unit) -> Unit,
    onAddTransaction: (String, TxType, BigDecimal, String, () -> Unit) -> Unit,
    onOpenLedger: () -> Unit,
    onOpenSimulator: () -> Unit,
    onClearError: () -> Unit,
) {
    var showCreateAccount by remember { mutableStateOf(false) }
    var txSheetType by remember { mutableStateOf<TxType?>(null) }

    when {
        state.isLoading && state.accounts.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        state.activeAccount == null -> {
            EmptyAccountsCard(onAddAccount = {
                onClearError()
                showCreateAccount = true
            })
        }
        else -> {
            HomeDashboardContent(
                state = state,
                account = state.activeAccount,
                onSelectAccount = onSelectAccount,
                onOpenCreateAccount = {
                    onClearError()
                    showCreateAccount = true
                },
                onQuickTx = { type ->
                    onClearError()
                    txSheetType = type
                },
                onOpenLedger = onOpenLedger,
                onOpenSimulator = onOpenSimulator,
            )
        }
    }

    if (showCreateAccount) {
        CreateAccountSheet(
            bootstrapConfig = state.bootstrapConfig,
            isSaving = state.isSaving,
            errorMessage = state.errorMessage,
            onDismiss = { showCreateAccount = false },
            onCreate = { params -> onCreateAccount(params) { showCreateAccount = false } },
        )
    }

    val activeId = state.activeAccount?.id
    val pendingType = txSheetType
    if (pendingType != null && activeId != null) {
        AddTransactionSheet(
            initialType = pendingType,
            currencyCode = state.activeAccount.currencyCode,
            isSaving = state.isSaving,
            errorMessage = state.errorMessage,
            onDismiss = { txSheetType = null },
            onSave = { type, amount, reason ->
                onAddTransaction(activeId, type, amount, reason) { txSheetType = null }
            },
        )
    }
}

@Composable
private fun EmptyAccountsCard(onAddAccount: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("No Bank Accounts Yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Add your first bank or savings account to track daily profit, ledgers, and cashflow.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onAddAccount,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add Account", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeDashboardContent(
    state: HomeUiState,
    account: BankAccount,
    onSelectAccount: (String) -> Unit,
    onOpenCreateAccount: () -> Unit,
    onQuickTx: (TxType) -> Unit,
    onOpenLedger: () -> Unit,
    onOpenSimulator: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            state.accounts.forEach { item ->
                FilterChip(
                    selected = item.id == account.id,
                    onClick = { onSelectAccount(item.id) },
                    label = { Text(item.bankName) },
                )
            }
            TextButton(onClick = onOpenCreateAccount) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("New")
            }
        }

        BalanceHeroCard(
            account = account,
            availableBalance = state.availableBalance,
        )

        QuickActionRow(
            onCredit = { onQuickTx(TxType.CREDIT) },
            onDebit = { onQuickTx(TxType.DEBIT) },
            onLedger = onOpenLedger,
            onSimulator = onOpenSimulator,
        )

        state.monthSummary?.let { summary ->
            MonthlySummaryCard(summary = summary, currency = account.currencyCode)
        }
    }
}

@Composable
private fun BalanceHeroCard(account: BankAccount, availableBalance: BigDecimal) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = Color.Transparent) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary),
                    ),
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "${account.bankName} · ${account.accountType.label}",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f),
            )
            Text(
                text = MoneyFormatter.formatCurrency(availableBalance, account.currencyCode),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            if (account.savingsPlan.isNotBlank()) {
                val planInfo = "${account.savingsPlan} · ${account.annualRatePercent}% p.a." +
                    " (${account.disburseType.label})"
                Text(
                    text = planInfo,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun QuickActionRow(
    onCredit: () -> Unit,
    onDebit: () -> Unit,
    onLedger: () -> Unit,
    onSimulator: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickActionButton(Icons.Default.ArrowDownward, "Credit", onCredit, Modifier.weight(1f))
        QuickActionButton(Icons.Default.ArrowUpward, "Debit", onDebit, Modifier.weight(1f))
        QuickActionButton(Icons.AutoMirrored.Filled.ListAlt, "Ledger", onLedger, Modifier.weight(1f))
        QuickActionButton(Icons.Default.Calculate, "Sim", onSimulator, Modifier.weight(1f))
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun MonthlySummaryCard(summary: MonthSummary, currency: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Monthly Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            SummaryMetricRow("Net Profit", MoneyFormatter.formatCurrency(summary.totalProfit, currency))
            SummaryMetricRow("Total Credits", MoneyFormatter.formatCurrency(summary.totalCredit, currency))
            SummaryMetricRow("Total Debits", MoneyFormatter.formatCurrency(summary.totalDebit, currency))
            SummaryMetricRow("Month Closing", MoneyFormatter.formatCurrency(summary.closingBalance, currency))
        }
    }
}

@Composable
private fun SummaryMetricRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
