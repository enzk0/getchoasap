package com.example.getchoasap.ringing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.getchoasap.inBackground

class NextRingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        inBackground(context) { app ->
            app.wakeUp.ringAgain()
            if (app.wakeUp.ring.value != null) AlarmService.start(context)
        }
    }
}
