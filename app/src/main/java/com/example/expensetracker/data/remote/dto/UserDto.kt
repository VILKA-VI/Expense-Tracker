package com.example.expensetracker.data.remote.dto

import com.squareup.moshi.Json

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val website: String,
    val company: CompanyDto?
)

data class CompanyDto(
    val name: String?
)

data class TodoDto(
    val id: Int,
    @Json(name = "userId") val userId: Int,
    val title: String,
    val completed: Boolean
)

