package com.example.getchoasap

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission

@RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
fun scheduleTest(context: Context) {
    val intent = Intent(context, AlarmReceiver::class.java)
    val pending = PendingIntent.getBroadcast(
        context, 1, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val time = System.currentTimeMillis() + 60_000
    val manager = context.getSystemService(AlarmManager::class.java)
    manager.setAlarmClock(AlarmManager.AlarmClockInfo(time, pending), pending)

}
