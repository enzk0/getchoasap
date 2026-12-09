package com.example.getchoasap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("Alarm", "ring")
        ContextCompat.startForegroundService(context, Intent(context, AlarmService::class.java))
    }
}