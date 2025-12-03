package com.example.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.example.expensetracker.data.local.DefaultCategories
import com.example.expensetracker.data.local.ExpenseDatabase
import com.example.expensetracker.data.local.dao.CategoryDao
import com.example.expensetracker.data.local.dao.RemoteTodoDao
import com.example.expensetracker.data.local.dao.RemoteUserDao
import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.repository.ExpenseRepositoryImpl
import com.example.expensetracker.data.repository.PeopleRepositoryImpl
import com.example.expensetracker.data.remote.api.JsonPlaceholderApi
import com.example.expensetracker.domain.repository.ExpenseRepository
import com.example.expensetracker.domain.repository.PeopleRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope
    ): ExpenseDatabase {
        val db = Room.databaseBuilder(
            context,
            ExpenseDatabase::class.java,
            "expense-tracker-db"
        ).fallbackToDestructiveMigration().build()

        scope.launch(Dispatchers.IO) {
            if (db.categoryDao().count() == 0) {
                db.categoryDao().insertAll(DefaultCategories.list)
            }
        }
        return db
    }

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob())

    @Provides
    fun provideCategoryDao(db: ExpenseDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideTransactionDao(db: ExpenseDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideRemoteUserDao(db: ExpenseDatabase): RemoteUserDao = db.remoteUserDao()

    @Provides
    fun provideRemoteTodoDao(db: ExpenseDatabase): RemoteTodoDao = db.remoteTodoDao()

    @Provides
    @Singleton
    fun provideExpenseRepository(
        categoryDao: CategoryDao,
        transactionDao: TransactionDao
    ): ExpenseRepository = ExpenseRepositoryImpl(
        categoryDao = categoryDao,
        transactionDao = transactionDao
    )

    @Provides
    @Singleton
    fun providePeopleRepository(
        api: JsonPlaceholderApi,
        userDao: RemoteUserDao,
        todoDao: RemoteTodoDao
    ): PeopleRepository = PeopleRepositoryImpl(
        api = api,
        userDao = userDao,
        todoDao = todoDao
    )
}

