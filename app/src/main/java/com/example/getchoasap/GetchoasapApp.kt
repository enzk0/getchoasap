package com.example.getchoasap

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.AlarmRepository
import com.example.getchoasap.ringing.WakeUp
import com.example.getchoasap.schedule.AndroidAlarmClock

class GetchoasapApp : Application() {
    val wakeUp = WakeUp()
    val alarmRepository by lazy {
        val database = Room.databaseBuilder(this, AlarmDatabase::class.java, "alarms.db")
            .fallbackToDestructiveMigrationFrom(true, 1)
            .build()
        AlarmRepository(database.alarmDao(), AndroidAlarmClock(this))
    }
}

val Context.getchoasapApp: GetchoasapApp
    get() = applicationContext as GetchoasapApp
