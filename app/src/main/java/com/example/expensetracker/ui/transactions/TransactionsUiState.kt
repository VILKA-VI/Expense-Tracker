package com.example.expensetracker.ui.transactions

import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val formState: TransactionFormState = TransactionFormState(),
    val isLoading: Boolean = true
)

