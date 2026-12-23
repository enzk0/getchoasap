package com.example.getchoasap

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.AlarmRepository
import com.example.getchoasap.ringing.WakeUp
import com.example.getchoasap.schedule.AndroidAlarmClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GetchoasapApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database by lazy {
        Room.databaseBuilder(this, AlarmDatabase::class.java, "alarms.db")
            .fallbackToDestructiveMigrationFrom(true, 1)
            .build()
    }
    val alarmRepository by lazy { AlarmRepository(database.alarmDao(), AndroidAlarmClock(this)) }
    val wakeUp = WakeUp(onEnded = { entry -> scope.launch { database.historyDao().insert(entry) } })
}

val Context.getchoasapApp: GetchoasapApp
    get() = applicationContext as GetchoasapApp
