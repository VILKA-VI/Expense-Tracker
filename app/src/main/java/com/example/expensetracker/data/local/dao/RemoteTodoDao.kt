package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.RemoteTodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RemoteTodoDao {

    @Query("SELECT * FROM remote_todos WHERE userId = :userId ORDER BY id")
    fun observeTodosForUser(userId: Int): Flow<List<RemoteTodoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(todos: List<RemoteTodoEntity>)

    @Query("DELETE FROM remote_todos WHERE userId = :userId")
    suspend fun clearForUser(userId: Int)
}

