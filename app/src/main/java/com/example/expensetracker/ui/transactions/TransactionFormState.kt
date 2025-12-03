package com.example.expensetracker.ui.transactions

import com.example.expensetracker.domain.model.TransactionType

data class TransactionFormState(
    val id: Long? = null,
    val amountInput: String = "",
    val selectedCategoryId: Long? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val dateMillis: Long = System.currentTimeMillis(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isCategoryDialogOpen: Boolean = false,
    val newCategoryName: String = "",
)

