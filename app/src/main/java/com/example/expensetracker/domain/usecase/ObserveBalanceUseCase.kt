package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.BalanceSummary
import com.example.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBalanceUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(): Flow<BalanceSummary> = repository.observeBalance()
}

