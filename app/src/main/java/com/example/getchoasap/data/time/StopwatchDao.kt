package com.example.getchoasap.data.time

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StopwatchDao {
    @Query("SELECT * FROM Stopwatch")
    fun get(): Flow<Stopwatch?>

    @Upsert
    suspend fun save(stopwatch: Stopwatch)
}
