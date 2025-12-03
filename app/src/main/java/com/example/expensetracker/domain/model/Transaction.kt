package com.example.expensetracker.domain.model

data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val category: Category,
    val date: Long,
    val type: TransactionType
)

