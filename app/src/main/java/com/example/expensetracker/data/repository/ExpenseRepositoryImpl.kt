package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.CategoryDao
import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.data.mapper.toEntity
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) : ExpenseRepository {

    override fun observeTransactions(): Flow<List<Transaction>> =
        transactionDao.observeTransactions().map { items ->
            items.map { it.toDomain() }
        }

    override fun observeCategories() = categoryDao.observeCategories().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun observeBalance() = transactionDao.observeBalance().map { tuple ->
        tuple.toDomain()
    }

    override fun observeExpenseCategoryBreakdown() =
        transactionDao.observeExpenseByCategory().map { tuples ->
            tuples.map { it.toDomain() }
        }

    override fun observeIncomeCategoryBreakdown() =
        transactionDao.observeIncomeByCategory().map { tuples ->
            tuples.map { it.toDomain() }
        }

    override suspend fun upsertTransaction(transaction: Transaction): Long {
        val id = transactionDao.upsert(transaction.toEntity())
        return if (transaction.id == 0L) id else transaction.id
    }

    override suspend fun deleteTransaction(id: Long) {
        transactionDao.getById(id)?.let { entity ->
            transactionDao.delete(entity)
        }
    }

    override suspend fun getTransaction(id: Long): Transaction? {
        val entity = transactionDao.getById(id) ?: return null
        val category = categoryDao.getById(entity.categoryId) ?: return null
        return entity.toDomain(category.name, category.colorHex)
    }

    override suspend fun upsertCategory(category: Category): Long =
        categoryDao.upsert(category.toEntity())
}

