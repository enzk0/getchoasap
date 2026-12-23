package com.example.getchoasap.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.getchoasap.GetchoasapApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("Alarm", "restore after ${intent.action}")

        val repository = (context.applicationContext as GetchoasapApp).alarmRepository
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.restoreAll()
            } finally {
                result.finish()
            }
        }
    }
}
