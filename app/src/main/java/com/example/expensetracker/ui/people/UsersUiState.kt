package com.example.expensetracker.ui.people

import com.example.expensetracker.domain.model.RemoteUser

data class UsersUiState(
    val users: List<RemoteUser> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

