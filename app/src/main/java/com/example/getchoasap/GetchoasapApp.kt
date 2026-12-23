package com.example.getchoasap

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.AlarmRepository
import com.example.getchoasap.ringing.WakeUp
import com.example.getchoasap.ringing.showMissedAlarm
import com.example.getchoasap.schedule.AndroidAlarmClock
import com.example.getchoasap.schedule.AndroidNextRingClock

class GetchoasapApp : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, AlarmDatabase::class.java, "alarms.db")
            .fallbackToDestructiveMigrationFrom(true, 1)
            .build()
    }
    val alarmRepository by lazy { AlarmRepository(database.alarmDao(), AndroidAlarmClock(this)) }
    val wakeUp by lazy {
        WakeUp(
            dao = database.wakeUpDao(),
            nextRing = AndroidNextRingClock(this),
            onMissed = { alarm -> showMissedAlarm(this, alarm) }
        )
    }
}

val Context.getchoasapApp: GetchoasapApp
    get() = applicationContext as GetchoasapApp
