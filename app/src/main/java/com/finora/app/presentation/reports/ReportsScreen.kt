package com.finora.app.presentation.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finora.app.domain.model.DailyLedgerRow
import com.finora.app.domain.util.MoneyFormatter
import com.finora.app.presentation.ledger.LedgerUiState

@Composable
fun ReportsScreen(
    state: LedgerUiState,
    onGoHome: () -> Unit,
) {
    val account = state.activeAccount
    val summary = state.monthSummary
    if (account == null || summary == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Unlock Wealth Analytics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Button(onClick = onGoHome, shape = RoundedCornerShape(14.dp)) {
                    Text("Configure an Account on Home")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Analytics · ${account.bankName}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Balance Trajectory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BalanceTrajectoryChart(rows = summary.rows)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cashflow Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                ReportMetric(
                    label = "Total Credits",
                    value = MoneyFormatter.formatCurrency(summary.totalCredit, account.currencyCode),
                )
                ReportMetric(
                    label = "Total Debits",
                    value = MoneyFormatter.formatCurrency(summary.totalDebit, account.currencyCode),
                )
                ReportMetric(
                    label = "Net Profit",
                    value = MoneyFormatter.formatCurrency(summary.totalProfit, account.currencyCode),
                )
                ReportMetric(
                    label = "Closing Balance",
                    value = MoneyFormatter.formatCurrency(summary.closingBalance, account.currencyCode),
                )
            }
        }
    }
}

@Composable
private fun BalanceTrajectoryChart(rows: List<DailyLedgerRow>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val values = rows.map { it.closingBalance.toFloat() }
    Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
        if (values.size < 2) return@Canvas
        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: 1f
        val span = (maxVal - minVal).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - ((value - minVal) / span) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
    }
}

@Composable
private fun ReportMetric(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}
