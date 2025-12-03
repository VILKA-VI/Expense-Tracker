package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.RemoteUserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RemoteUserDao {

    @Query("SELECT * FROM remote_users ORDER BY name")
    fun observeUsers(): Flow<List<RemoteUserEntity>>

    @Query("SELECT * FROM remote_users WHERE id = :id")
    fun observeUser(id: Int): Flow<RemoteUserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<RemoteUserEntity>)

    @Query("DELETE FROM remote_users")
    suspend fun clearAll()
}

