package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.CategoryBreakdown
import com.example.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveExpenseCategoryBreakdownUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(): Flow<List<CategoryBreakdown>> =
        repository.observeExpenseCategoryBreakdown()
}

