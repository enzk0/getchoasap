package com.example.getchoasap.ringing

import android.content.Context
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.wakeup.WakeUp

suspend fun startRinging(context: Context, quietly: Boolean = false, work: suspend WakeUp.() -> Unit) {
    val wakeUp = context.getchoasapApp.wakeUp
    wakeUp.work()
    if (wakeUp.ring.value != null) AlarmService.start(context, quietly)
}
