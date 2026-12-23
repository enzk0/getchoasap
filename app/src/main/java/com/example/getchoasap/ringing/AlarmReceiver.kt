package com.example.getchoasap.ringing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.getchoasap.withAlarmRepository

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        withAlarmRepository(context) { repository ->
            if (repository.rang(alarmId)) {
                Log.d("Alarm", "ring")
                AlarmService.start(context)
            }
        }
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarmId"
    }
}
