package com.example.getchoasap.ringing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.schedule.AndroidAlarmClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(AndroidAlarmClock.EXTRA_ALARM_ID, -1)
        val repository = (context.applicationContext as GetchoasapApp).alarmRepository
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (repository.rang(alarmId)) {
                    Log.d("Alarm", "ring")
                    ContextCompat.startForegroundService(context, Intent(context, AlarmService::class.java))
                }
            } finally {
                result.finish()
            }
        }
    }
}
