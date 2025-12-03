package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.RemoteTodo
import com.example.expensetracker.domain.model.RemoteUser
import kotlinx.coroutines.flow.Flow

interface PeopleRepository {
    fun observeUsers(): Flow<List<RemoteUser>>
    fun observeUser(userId: Int): Flow<RemoteUser?>
    fun observeTodos(userId: Int): Flow<List<RemoteTodo>>
    suspend fun refreshUsers(): Result<Unit>
    suspend fun refreshTodos(userId: Int): Result<Unit>
}

