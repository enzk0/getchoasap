package com.example.getchoasap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(AndroidAlarmClock.EXTRA_ALARM_ID, -1)

        val dao = AlarmDatabase.getInstance(context).alarmDao()
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val alarm = dao.getById(alarmId)
                if (alarm != null) {
                    if (alarm.days.isEmpty()) {
                        dao.update(alarm.copy(enabled = false))
                    } else {
                        scheduleAlarm(context, alarm)
                    }
                }
            } finally {
                result.finish()
            }
        }

        Log.d("Alarm", "ring")
        ContextCompat.startForegroundService(context, Intent(context, AlarmService::class.java))
    }
}