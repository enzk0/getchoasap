package com.example.getchoasap

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.AlarmRepository
import com.example.getchoasap.ringing.Getcho
import com.example.getchoasap.schedule.AndroidAlarmClock

class GetchoasapApp : Application() {
    val getcho = Getcho()
    val alarmRepository by lazy {
        val database = Room.databaseBuilder(this, AlarmDatabase::class.java, "alarms.db")
            .fallbackToDestructiveMigration(true)
            .build()
        AlarmRepository(database.alarmDao(), AndroidAlarmClock(this))
    }
}

val Context.getchoasapApp: GetchoasapApp
    get() = applicationContext as GetchoasapApp
