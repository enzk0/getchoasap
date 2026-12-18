package com.example.getchoasap.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.getchoasap.data.Alarm
import com.example.getchoasap.ringing.AlarmReceiver
import java.time.LocalDateTime

interface AlarmClock {
    fun set(id: Int, triggerAtMillis: Long)
    fun cancel(id: Int)
}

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

fun nextTrigger(alarm: Alarm, now: LocalDateTime): LocalDateTime {
    val alarmDate = now.toLocalDate().atTime(alarm.hour, alarm.minute)
    if (alarm.days.isEmpty()) {
        return if (alarmDate.isAfter(now)) alarmDate else alarmDate.plusDays(1)
    } else {
        for (i in 0..7){
            val candidate = alarmDate.plusDays(i.toLong())
            if (candidate.isAfter(now) && candidate.dayOfWeek in alarm.days ){
                return candidate
            }
        }
        return alarmDate.plusDays(7)
    }
}
