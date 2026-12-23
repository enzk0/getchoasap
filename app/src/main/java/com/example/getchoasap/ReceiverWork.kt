package com.example.getchoasap

import android.content.BroadcastReceiver
import android.content.Context
import com.example.getchoasap.data.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun BroadcastReceiver.withAlarmRepository(context: Context, work: suspend (AlarmRepository) -> Unit) {
    val repository = (context.applicationContext as GetchoasapApp).alarmRepository
    val result = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            work(repository)
        } finally {
            result.finish()
        }
    }
}
