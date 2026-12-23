package com.example.getchoasap.ringing

import android.content.Context
import com.example.getchoasap.getchoasapApp

suspend fun ringWith(context: Context, quietly: Boolean = false, work: suspend WakeUp.() -> Unit) {
    val wakeUp = context.getchoasapApp.wakeUp
    wakeUp.work()
    if (wakeUp.ring.value != null) AlarmService.start(context, quietly)
}
