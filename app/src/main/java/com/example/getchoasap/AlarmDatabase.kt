package com.example.getchoasap

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Alarm::class], version = 1)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    companion object {
        private var instance: AlarmDatabase? = null

        fun getInstance(context: Context): AlarmDatabase =
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AlarmDatabase::class.java,
                "alarms.db"
            ).build().also { instance = it }
    }
}