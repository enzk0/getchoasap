package com.example.getchoasap.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.getchoasap.data.alarm.AlarmClock
import com.example.getchoasap.system.openAppIntent

class AndroidAlarmClock(
    context: Context,
    private val receiver: Class<out BroadcastReceiver>
) : AlarmClock {
    private val context = context.applicationContext
    private val manager = context.getSystemService(AlarmManager::class.java)

    override fun set(id: Int, triggerAtMillis: Long) {
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, openAppIntent(context)), ringIntent(id))
    }

    override fun cancel(id: Int) {
        manager.cancel(ringIntent(id))
    }

    private fun ringIntent(id: Int): PendingIntent {
        val intent = Intent(context, receiver).putExtra(EXTRA_ID, id)
        return PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_ID = "alarmId"
    }
}
