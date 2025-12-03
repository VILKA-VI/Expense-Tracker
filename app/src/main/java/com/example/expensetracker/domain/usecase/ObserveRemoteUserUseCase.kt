package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.model.RemoteUser
import com.example.expensetracker.domain.repository.PeopleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRemoteUserUseCase @Inject constructor(
    private val repository: PeopleRepository
) {
    operator fun invoke(userId: Int): Flow<RemoteUser?> =
        repository.observeUser(userId)
}

