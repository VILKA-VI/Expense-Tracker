package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.data.local.entity.TransactionWithCategory
import com.example.expensetracker.domain.model.Transaction

fun TransactionWithCategory.toDomain(): Transaction = Transaction(
    id = transaction.id,
    amount = transaction.amount,
    category = category.toDomain(),
    date = transaction.date,
    type = transaction.type
)

fun TransactionEntity.toDomain(categoryName: String, categoryColor: Long): Transaction =
    Transaction(
        id = id,
        amount = amount,
        category = com.example.expensetracker.domain.model.Category(
            id = categoryId,
            name = categoryName,
            colorHex = categoryColor
        ),
        date = date,
        type = type
    )

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    categoryId = category.id,
    date = date,
    type = type
)

