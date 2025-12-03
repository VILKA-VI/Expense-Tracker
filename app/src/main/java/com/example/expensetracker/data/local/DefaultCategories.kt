package com.example.expensetracker.data.local

import com.example.expensetracker.data.local.entity.CategoryEntity

object DefaultCategories {
    val list = listOf(
        CategoryEntity(name = "Продукты", colorHex = 0xFF4CAF50UL.toLong()),
        CategoryEntity(name = "Транспорт", colorHex = 0xFF2196F3UL.toLong()),
        CategoryEntity(name = "Развлечения", colorHex = 0xFFF06292UL.toLong()),
        CategoryEntity(name = "Жильё", colorHex = 0xFFFFB300UL.toLong()),
        CategoryEntity(name = "Зарплата", colorHex = 0xFF66BB6AUL.toLong()),
        CategoryEntity(name = "Подарки", colorHex = 0xFF9575CDUL.toLong())
    )
}

