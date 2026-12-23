package com.example.getchoasap.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.getchoasap.data.AlarmClock
import com.example.getchoasap.ringing.AlarmReceiver

class AndroidAlarmClock(context: Context) : AlarmClock {
    private val context = context.applicationContext
    private val manager = context.getSystemService(AlarmManager::class.java)

    override fun set(id: Int, triggerAtMillis: Long) {
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, openAppIntent()), ringIntent(id))
    }

    override fun cancel(id: Int) {
        manager.cancel(ringIntent(id))
    }

    private fun openAppIntent(): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { launch ->
            PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_IMMUTABLE)
        }

    private fun ringIntent(id: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).putExtra(AlarmReceiver.EXTRA_ALARM_ID, id)
        return PendingIntent.getBroadcast(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
