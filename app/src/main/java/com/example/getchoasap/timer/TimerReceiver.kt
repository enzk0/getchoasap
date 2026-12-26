package com.example.getchoasap.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.getchoasap.schedule.AndroidAlarmClock
import com.example.getchoasap.system.inBackground

class TimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val timerId = intent.getIntExtra(AndroidAlarmClock.EXTRA_ID, -1)
        inBackground(context) { app ->
            app.timerRepository.rang(timerId)
            if (app.timerRepository.ringing.value.isNotEmpty()) TimerService.start(context)
        }
    }
}
