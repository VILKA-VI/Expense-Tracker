package com.example.expensetracker.data.local.dto

data class CategoryBreakdownTuple(
    val categoryId: Long,
    val name: String,
    val colorHex: Long,
    val total: Double
)

