package com.example.expensetracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.expensetracker.data.local.dao.CategoryDao
import com.example.expensetracker.data.local.dao.RemoteTodoDao
import com.example.expensetracker.data.local.dao.RemoteUserDao
import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.local.converter.TransactionTypeConverter
import com.example.expensetracker.data.local.entity.CategoryEntity
import com.example.expensetracker.data.local.entity.RemoteTodoEntity
import com.example.expensetracker.data.local.entity.RemoteUserEntity
import com.example.expensetracker.data.local.entity.TransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        RemoteUserEntity::class,
        RemoteTodoEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(TransactionTypeConverter::class)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun remoteUserDao(): RemoteUserDao
    abstract fun remoteTodoDao(): RemoteTodoDao
}

