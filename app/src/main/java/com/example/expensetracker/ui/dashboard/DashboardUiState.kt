package com.example.expensetracker.ui.dashboard

import com.example.expensetracker.domain.model.BalanceSummary
import com.example.expensetracker.domain.model.CategoryBreakdown
import com.example.expensetracker.domain.model.Transaction

data class DashboardUiState(
    val balance: BalanceSummary = BalanceSummary(),
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdown> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    val selectedBreakdown: BreakdownType = BreakdownType.EXPENSE
)

