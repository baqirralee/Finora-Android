package com.finora.app.presentation.simulator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.finora.app.domain.model.DisburseType
import com.finora.app.domain.util.MoneyFormatter
import java.math.BigDecimal

@Composable
fun SimulatorScreen(
    state: SimulatorUiState,
    onCalculate: (BigDecimal, BigDecimal, BigDecimal, Int, DisburseType) -> Unit,
) {
    var principalText by remember { mutableStateOf("100000") }
    var rateText by remember { mutableStateOf("12.0") }
    var taxText by remember { mutableStateOf("15.0") }
    var months by remember { mutableIntStateOf(12) }
    var disburseType by remember { mutableStateOf(DisburseType.MONTHLY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Profit Simulator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = principalText,
            onValueChange = { principalText = MoneyFormatter.filterDecimalInput(it) },
            label = { Text("Principal Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = rateText,
                onValueChange = { rateText = MoneyFormatter.filterDecimalInput(it, 2) },
                label = { Text("Annual Rate %") },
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
            listOf(3, 6, 12, 36).forEach { m ->
                FilterChip(selected = months == m, onClick = { months = m }, label = { Text("${m}M") })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DisburseType.entries.forEach { type ->
                FilterChip(
                    selected = disburseType == type,
                    onClick = { disburseType = type },
                    label = { Text(type.label) },
                )
            }
        }
        Button(
            onClick = {
                onCalculate(
                    principalText.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    rateText.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    taxText.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    months,
                    disburseType,
                )
            },
            enabled = !state.isCalculating,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("Calculate Projection", fontWeight = FontWeight.Bold)
        }

        state.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        state.result?.let { res ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Projected Return", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SimRow("Gross Profit", MoneyFormatter.formatCurrency(res.grossProfit))
                    SimRow("Tax Deducted", MoneyFormatter.formatCurrency(res.taxDeducted))
                    SimRow("Net Profit", MoneyFormatter.formatCurrency(res.netProfit))
                    SimRow("Final Balance", MoneyFormatter.formatCurrency(res.finalBalance))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SimRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}
