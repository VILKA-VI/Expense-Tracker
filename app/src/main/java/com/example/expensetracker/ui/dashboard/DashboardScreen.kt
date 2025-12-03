package com.example.expensetracker.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.domain.model.CategoryBreakdown
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardRoute(
    onAddTransaction: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    DashboardScreen(
        state = state,
        onAddTransaction = onAddTransaction,
        onBreakdownTypeSelected = viewModel::onBreakdownTypeSelected
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onAddTransaction: () -> Unit,
    onBreakdownTypeSelected: (BreakdownType) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            BalanceCard(
                balance = state.balance.balance,
                income = state.balance.income,
                expense = state.balance.expense
            )
        }
        item {
            BreakdownToggleRow(
                selected = state.selectedBreakdown,
                onSelect = onBreakdownTypeSelected
            )
            Spacer(modifier = Modifier.height(16.dp))
            val (title, emptyMessage, breakdown) = when (state.selectedBreakdown) {
                BreakdownType.EXPENSE -> Triple(
                    "Диаграмма расходов",
                    "Добавьте расходы, чтобы увидеть распределение.",
                    state.expenseBreakdown
                )
                BreakdownType.INCOME -> Triple(
                    "Диаграмма доходов",
                    "Добавьте доходы, чтобы увидеть распределение.",
                    state.incomeBreakdown
                )
            }
            BreakdownChart(
                title = title,
                emptyMessage = emptyMessage,
                breakdown = breakdown
            )
        }
        item {
            Text(
                text = "Недавние операции",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(state.recentTransactions) { transaction ->
            TransactionRow(transaction = transaction)
        }
        if (state.recentTransactions.isEmpty()) {
            item {
                Text(
                    text = "Пока нет операций. Добавьте первую!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Button(onClick = onAddTransaction, modifier = Modifier.fillMaxWidth()) {
                Text("Добавить операцию")
            }
        }
    }
}

@Composable
private fun BreakdownToggleRow(
    selected: BreakdownType,
    onSelect: (BreakdownType) -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BreakdownType.values().forEach { type ->
                val label = if (type == BreakdownType.EXPENSE) "Расходы" else "Доходы"
                val icon = if (type == BreakdownType.EXPENSE) Icons.Outlined.TrendingDown else Icons.Outlined.TrendingUp
                FilterChip(
                    selected = selected == type,
                    onClick = { onSelect(type) },
                    label = { Text(label) },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Double, income: Double, expense: Double) {
    val currency = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Баланс", style = MaterialTheme.typography.titleMedium)
            Text(
                text = currency.format(balance),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Доходы")
                    Text(text = currency.format(income))
                }
                Column {
                    Text(text = "Расходы")
                    Text(text = currency.format(expense))
                }
            }
        }
    }
}

@Composable
private fun BreakdownChart(
    title: String,
    emptyMessage: String,
    breakdown: List<CategoryBreakdown>
) {
    if (breakdown.isEmpty()) {
        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(emptyMessage)
            }
        }
        return
    }
    val total = breakdown.sumOf { it.total }.takeIf { it > 0 } ?: return
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
                Canvas(
                    modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .padding(end = 16.dp)
                ) {
                val diameter = size.minDimension
                val rectSize = Size(diameter, diameter)
                val topLeft = Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f
                )
                var startAngle = -90f
                breakdown.forEach { item ->
                    val sweep = (item.total / total).toFloat() * 360f
                    drawArc(
                        color = Color(item.category.colorHex.toInt()),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = topLeft,
                        size = rectSize
                    )
                    startAngle += sweep
                }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    breakdown.forEach { item ->
                        val percent = (item.total / total * 100).toInt()
                        Text("${item.category.name} — $percent%")
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val currency = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
    val formatter = SimpleDateFormat("dd MMM", Locale.getDefault())
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(transaction.category.name, fontWeight = FontWeight.SemiBold)
                Text(formatter.format(Date(transaction.date)))
            }
            val isIncome = transaction.type == TransactionType.INCOME
            val sign = if (isIncome) "+" else "-"
            Text(
                text = "$sign${currency.format(transaction.amount)}",
                color = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

