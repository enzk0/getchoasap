package com.example.getchoasap.data.alarm

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    @Query("SELECT * FROM Alarm ORDER BY hour, minute")
    fun getAll(): Flow<List<Alarm>>

    @Query("SELECT * FROM ALARM WHERE enabled = 1")
    suspend fun getEnabled(): List<Alarm>

    @Query("SELECT * FROM ALARM WHERE id = :id")
    suspend fun getById(id: Int): Alarm?

    @Insert
    suspend fun insert(alarm: Alarm): Long

    @Update
    suspend fun update(alarm: Alarm)

    @Delete
    suspend fun delete(alarm: Alarm)
}
