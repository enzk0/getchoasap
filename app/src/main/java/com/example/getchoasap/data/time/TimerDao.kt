package com.example.getchoasap.data.time

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TimerDao {
    @Query("SELECT * FROM Timer ORDER BY id")
    fun getAll(): Flow<List<Timer>>

    @Query("SELECT * FROM Timer WHERE id = :id")
    suspend fun getById(id: Int): Timer?

    @Insert
    suspend fun insert(timer: Timer): Long

    @Update
    suspend fun update(timer: Timer)

    @Delete
    suspend fun delete(timer: Timer)
}
