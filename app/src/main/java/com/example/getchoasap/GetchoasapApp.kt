package com.example.getchoasap

import android.app.Application

class GetchoasapApp : Application() {
    val alarmRepository by lazy {
        AlarmRepository(AlarmDatabase.getInstance(this).alarmDao(), AndroidAlarmClock(this))
    }
}
