package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.RemoteTodoDao
import com.example.expensetracker.data.local.dao.RemoteUserDao
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.data.mapper.toEntity
import com.example.expensetracker.data.remote.api.JsonPlaceholderApi
import com.example.expensetracker.domain.model.RemoteTodo
import com.example.expensetracker.domain.model.RemoteUser
import com.example.expensetracker.domain.repository.PeopleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PeopleRepositoryImpl @Inject constructor(
    private val api: JsonPlaceholderApi,
    private val userDao: RemoteUserDao,
    private val todoDao: RemoteTodoDao
) : PeopleRepository {

    override fun observeUsers(): Flow<List<RemoteUser>> =
        userDao.observeUsers().map { list -> list.map { it.toDomain() } }

    override fun observeUser(userId: Int): Flow<RemoteUser?> =
        userDao.observeUser(userId).map { it?.toDomain() }

    override fun observeTodos(userId: Int): Flow<List<RemoteTodo>> =
        todoDao.observeTodosForUser(userId).map { todos ->
            todos.map { it.toDomain() }
        }

    override suspend fun refreshUsers(): Result<Unit> = runCatching {
        val remoteUsers = api.getUsers().map { it.toEntity() }
        userDao.clearAll()
        userDao.insertAll(remoteUsers)
    }

    override suspend fun refreshTodos(userId: Int): Result<Unit> = runCatching {
        val remoteTodos = api.getTodos(userId).map { it.toEntity() }
        todoDao.clearForUser(userId)
        todoDao.insertAll(remoteTodos)
    }
}

