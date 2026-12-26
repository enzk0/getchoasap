package com.example.getchoasap.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.getchoasap.ringing.NextRingReceiver
import com.example.getchoasap.system.openAppIntent
import com.example.getchoasap.wakeup.NextRingClock

class AndroidNextRingClock(context: Context) : NextRingClock {
    private val context = context.applicationContext
    private val manager = context.getSystemService(AlarmManager::class.java)

    override fun set(triggerAtMillis: Long) {
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, openAppIntent(context)), ringIntent())
    }

    override fun cancel() {
        manager.cancel(ringIntent())
    }

    private fun ringIntent(): PendingIntent = PendingIntent.getBroadcast(
        context, 0, Intent(context, NextRingReceiver::class.java), PendingIntent.FLAG_IMMUTABLE
    )
}
