package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.BalanceSummary
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.CategoryBreakdown
import com.example.expensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeTransactions(): Flow<List<Transaction>>
    fun observeCategories(): Flow<List<Category>>
    fun observeBalance(): Flow<BalanceSummary>
    fun observeExpenseCategoryBreakdown(): Flow<List<CategoryBreakdown>>
    fun observeIncomeCategoryBreakdown(): Flow<List<CategoryBreakdown>>
    suspend fun upsertTransaction(transaction: Transaction): Long
    suspend fun deleteTransaction(id: Long)
    suspend fun getTransaction(id: Long): Transaction?
    suspend fun upsertCategory(category: Category): Long
}

