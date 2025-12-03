package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.dto.BalanceTuple
import com.example.expensetracker.data.local.dto.CategoryBreakdownTuple
import com.example.expensetracker.domain.model.BalanceSummary
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.CategoryBreakdown

fun BalanceTuple?.toDomain(): BalanceSummary = BalanceSummary(
    income = this?.income ?: 0.0,
    expense = this?.expense ?: 0.0
)

fun CategoryBreakdownTuple.toDomain(): CategoryBreakdown = CategoryBreakdown(
    category = Category(
        id = categoryId,
        name = name,
        colorHex = colorHex
    ),
    total = total
)

