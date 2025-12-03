package com.example.expensetracker.data.remote.api

import com.example.expensetracker.data.remote.dto.TodoDto
import com.example.expensetracker.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Query

interface JsonPlaceholderApi {

    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @GET("todos")
    suspend fun getTodos(
        @Query("userId") userId: Int
    ): List<TodoDto>
}

