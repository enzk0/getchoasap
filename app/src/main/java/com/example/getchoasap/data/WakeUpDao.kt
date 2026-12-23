package com.example.getchoasap.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
interface WakeUpDao {
    @Query("SELECT * FROM SavedWakeUp")
    suspend fun get(): SavedWakeUp?

    @Upsert
    suspend fun save(wakeUp: SavedWakeUp)

    @Query("DELETE FROM SavedWakeUp")
    suspend fun delete()

    @Insert
    suspend fun insert(entry: HistoryEntry)

    @Transaction
    suspend fun end(entry: HistoryEntry) {
        insert(entry)
        delete()
    }
}
