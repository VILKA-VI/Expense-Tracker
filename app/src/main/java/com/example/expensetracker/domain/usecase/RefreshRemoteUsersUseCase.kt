package com.example.expensetracker.domain.usecase

import com.example.expensetracker.domain.repository.PeopleRepository
import javax.inject.Inject

class RefreshRemoteUsersUseCase @Inject constructor(
    private val repository: PeopleRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshUsers()
}

