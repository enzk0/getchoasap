package com.example.getchoasap.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import com.example.getchoasap.system.openAppIntent

fun Context.canBookAlarms(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

fun Context.bookAlarm(triggerAtMillis: Long, ringIntent: PendingIntent) {
    if (!canBookAlarms()) return
    getSystemService(AlarmManager::class.java)
        .setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, openAppIntent(this)), ringIntent)
}
