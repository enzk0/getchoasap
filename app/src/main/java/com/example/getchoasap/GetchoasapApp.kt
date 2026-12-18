package com.example.getchoasap

import android.app.Application
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.AlarmRepository
import com.example.getchoasap.schedule.AndroidAlarmClock

class GetchoasapApp : Application() {
    val alarmRepository by lazy {
        AlarmRepository(AlarmDatabase.getInstance(this).alarmDao(), AndroidAlarmClock(this))
    }
}
