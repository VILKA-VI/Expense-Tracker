package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.RemoteUser
import com.example.expensetracker.domain.repository.PeopleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRemoteUsersUseCase @Inject constructor(
    private val repository: PeopleRepository
) {
    operator fun invoke(): Flow<List<RemoteUser>> = repository.observeUsers()
}

