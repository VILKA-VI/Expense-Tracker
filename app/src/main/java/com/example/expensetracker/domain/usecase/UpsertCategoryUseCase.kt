package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

class UpsertCategoryUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(category: Category): Long =
        repository.upsertCategory(category)
}

