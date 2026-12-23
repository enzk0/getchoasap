package com.example.getchoasap.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.getchoasap.inBackground

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("Alarm", "restore after ${intent.action}")
        inBackground(context) { app ->
            app.alarmRepository.restoreAll()
            app.wakeUp.restore()
        }
    }
}
