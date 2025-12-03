package com.example.expensetracker.domain.model

data class BalanceSummary(
    val income: Double = 0.0,
    val expense: Double = 0.0
) {
    val balance: Double = income - expense
}

