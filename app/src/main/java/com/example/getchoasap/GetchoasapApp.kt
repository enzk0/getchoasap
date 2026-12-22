package com.example.getchoasap

import android.app.Application
import androidx.room.Room
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.AlarmRepository
import com.example.getchoasap.schedule.AndroidAlarmClock

class GetchoasapApp : Application() {
    val alarmRepository by lazy {
        val database = Room.databaseBuilder(this, AlarmDatabase::class.java, "alarms.db")
            .fallbackToDestructiveMigration(true)
            .build()
        AlarmRepository(database.alarmDao(), AndroidAlarmClock(this))
    }
}
