package com.example.getchoasap.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.getchoasap.withAlarmRepository

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("Alarm", "restore after ${intent.action}")
        withAlarmRepository(context) { repository -> repository.restoreAll() }
    }
}
