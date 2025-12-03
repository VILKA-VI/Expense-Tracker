package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

class UpsertTransactionUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(transaction: Transaction): Long =
        repository.upsertTransaction(transaction)
}

