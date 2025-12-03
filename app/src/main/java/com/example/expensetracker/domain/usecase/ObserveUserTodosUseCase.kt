package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.RemoteTodo
import com.example.expensetracker.domain.repository.PeopleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveUserTodosUseCase @Inject constructor(
    private val repository: PeopleRepository
) {
    operator fun invoke(userId: Int): Flow<List<RemoteTodo>> =
        repository.observeTodos(userId)
}

