package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.RemoteTodoEntity
import com.example.expensetracker.data.local.entity.RemoteUserEntity
import com.example.expensetracker.data.remote.dto.TodoDto
import com.example.expensetracker.data.remote.dto.UserDto
import com.example.expensetracker.domain.model.RemoteTodo
import com.example.expensetracker.domain.model.RemoteUser

fun UserDto.toEntity(): RemoteUserEntity = RemoteUserEntity(
    id = id,
    name = name,
    email = email,
    phone = phone,
    companyName = company?.name ?: "",
    website = website
)

fun RemoteUserEntity.toDomain(): RemoteUser = RemoteUser(
    id = id,
    name = name,
    email = email,
    phone = phone,
    companyName = companyName,
    website = website
)

fun TodoDto.toEntity(): RemoteTodoEntity = RemoteTodoEntity(
    id = id,
    userId = userId,
    title = title,
    completed = completed
)

fun RemoteTodoEntity.toDomain(): RemoteTodo = RemoteTodo(
    id = id,
    userId = userId,
    title = title,
    completed = completed
)

