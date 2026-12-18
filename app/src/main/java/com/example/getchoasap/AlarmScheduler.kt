package com.example.getchoasap

import android.content.Context
import java.time.LocalDateTime
import java.time.ZoneId

fun scheduleAlarm(context: Context, alarm: Alarm) {
    val time = nextTrigger(alarm, LocalDateTime.now()).atZone(ZoneId.systemDefault()).toInstant()
        .toEpochMilli()
    AndroidAlarmClock(context).set(alarm.id, time)
}

fun cancelAlarm(context: Context, alarm: Alarm) {
    AndroidAlarmClock(context).cancel(alarm.id)
}
