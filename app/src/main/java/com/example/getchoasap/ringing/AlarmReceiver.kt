package com.example.getchoasap.ringing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.getchoasap.schedule.AndroidAlarmClock
import com.example.getchoasap.system.inBackground

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(AndroidAlarmClock.EXTRA_ID, -1)
        inBackground(context) { app ->
            app.alarmRepository.rang(alarmId)?.let { alarm ->
                Log.d("Alarm", "ring ${alarm.id}")
                startRinging(context) { start(alarm) }
            }
        }
    }
}
