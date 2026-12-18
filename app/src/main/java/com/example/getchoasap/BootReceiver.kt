package com.example.getchoasap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("Boot", "boot")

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
