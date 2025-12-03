package com.example.expensetracker.domain.model

data class RemoteUser(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val companyName: String,
    val website: String
)

data class RemoteTodo(
    val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean
)

