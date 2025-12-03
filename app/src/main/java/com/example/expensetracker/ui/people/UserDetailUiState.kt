package com.example.expensetracker.ui.people

import com.example.expensetracker.domain.model.RemoteTodo
import com.example.expensetracker.domain.model.RemoteUser

data class UserDetailUiState(
    val user: RemoteUser? = null,
    val todos: List<RemoteTodo> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

