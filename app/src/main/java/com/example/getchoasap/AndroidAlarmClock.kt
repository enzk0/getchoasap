package com.example.getchoasap

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

class AndroidAlarmClock(context: Context) : AlarmClock {
    private val context = context.applicationContext
    private val manager = context.getSystemService(AlarmManager::class.java)

    override fun set(id: Int, triggerAtMillis: Long) {
        val pending = ringIntent(id)
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, pending), pending)
    }

    override fun cancel(id: Int) {
        manager.cancel(ringIntent(id))
    }

    private fun ringIntent(id: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).putExtra(EXTRA_ALARM_ID, id)
        return PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarmId"
    }
}
