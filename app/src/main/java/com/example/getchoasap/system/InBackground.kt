package com.example.getchoasap.system

import android.content.BroadcastReceiver
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.getchoasapApp

fun BroadcastReceiver.inBackground(context: Context, work: suspend (GetchoasapApp) -> Unit) {
    val app = context.getchoasapApp
    val result = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            work(app)
        } finally {
            result.finish()
        }
    }
}
