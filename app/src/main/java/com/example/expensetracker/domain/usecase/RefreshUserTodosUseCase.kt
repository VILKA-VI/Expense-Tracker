package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.repository.PeopleRepository
import javax.inject.Inject

class RefreshUserTodosUseCase @Inject constructor(
    private val repository: PeopleRepository
) {
    suspend operator fun invoke(userId: Int): Result<Unit> =
        repository.refreshTodos(userId)
}

