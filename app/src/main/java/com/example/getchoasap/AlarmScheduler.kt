package com.example.getchoasap

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId


fun scheduleAlarm(context: Context, alarm: Alarm) {
    val intent = Intent(context, AlarmReceiver::class.java).putExtra("alarmId", alarm.id)
    val pending = PendingIntent.getBroadcast(
        context, alarm.id, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val time = nextTrigger(alarm, LocalDateTime.now()).atZone(ZoneId.systemDefault()).toInstant()
        .toEpochMilli()
    val manager = context.getSystemService(AlarmManager::class.java)
    manager.setAlarmClock(AlarmManager.AlarmClockInfo(time, pending), pending)

}

fun cancelAlarm(context: Context, alarm: Alarm) {
    val intent = Intent(context, AlarmReceiver::class.java)
    val pending = PendingIntent.getBroadcast(
        context, alarm.id, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val manager = context.getSystemService(AlarmManager::class.java)
    manager.cancel(pending)
}
