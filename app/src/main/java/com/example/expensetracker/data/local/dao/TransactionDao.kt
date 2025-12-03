package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.expensetracker.data.local.dto.BalanceTuple
import com.example.expensetracker.data.local.dto.CategoryBreakdownTuple
import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.data.local.entity.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Transaction
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun observeTransactions(): Flow<List<TransactionWithCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity): Long

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query(
        """
            SELECT 
                SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as income,
                SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as expense
            FROM transactions
        """
    )
    fun observeBalance(): Flow<BalanceTuple?>

    @Query(
        """
            SELECT 
                c.id as categoryId,
                c.name as name,
                c.colorHex as colorHex,
                COALESCE(SUM(t.amount), 0) as total
            FROM categories c
            LEFT JOIN transactions t ON t.categoryId = c.id AND t.type = 'EXPENSE'
            GROUP BY c.id
            ORDER BY total DESC
        """
    )
    fun observeExpenseByCategory(): Flow<List<CategoryBreakdownTuple>>

    @Query(
        """
            SELECT 
                c.id as categoryId,
                c.name as name,
                c.colorHex as colorHex,
                COALESCE(SUM(t.amount), 0) as total
            FROM categories c
            LEFT JOIN transactions t ON t.categoryId = c.id AND t.type = 'INCOME'
            GROUP BY c.id
            ORDER BY total DESC
        """
    )
    fun observeIncomeByCategory(): Flow<List<CategoryBreakdownTuple>>
}

