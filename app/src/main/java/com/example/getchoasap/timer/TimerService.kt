package com.example.getchoasap.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.getchoasap.R
import com.example.getchoasap.data.time.Timer
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.sound.AlarmSound
import com.example.getchoasap.system.NotificationIds
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TimerService : Service() {
    private val sound = AlarmSound(this)
    private val timers by lazy { getchoasapApp.timerRepository }
    private val scope = MainScope()
    private var soundJob: Job? = null
    private var waitForEnd: Job? = null
    private var sounding = emptyList<Timer>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        show()
        if (intent?.action == ACTION_STOP) scope.launch { timers.stopRinging() }
        if (soundJob == null) {
            soundJob = scope.launch { playWhenAllowed() }
            scope.launch { timers.goQuietInTime() }
        }
        stopWhenQuiet(startId)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sound.stop()
        if (waitForEnd?.isActive == true) timers.beQuiet()
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun playWhenAllowed() {
        timers.sounding.collect { current ->
            sounding = current
            if (current.isNotEmpty()) sound.start() else sound.stop()
            if (timers.ringing.value.isNotEmpty()) show()
        }
    }

    private fun stopWhenQuiet(startId: Int) {
        waitForEnd?.cancel()
        waitForEnd = scope.launch {
            timers.ringing.first { it.isEmpty() }
            stopSelf(startId)
        }
    }

    private fun show() {
        if (sounding.isEmpty()) {
            startForeground(NotificationIds.TIMER_WAITS, notification(waiting = true))
        } else {
            startForeground(NotificationIds.TIMER_SOUNDS, notification(waiting = false))
        }
    }

    private fun notification(waiting: Boolean): Notification {
        val channel = NotificationChannel(CHANNEL_ID, "Timers", NotificationManager.IMPORTANCE_HIGH)
        channel.setSound(null, null)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val openScreen = PendingIntent.getActivity(
            this, 3, TimesUpActivity.intent(this), PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this, 0, intent(this).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Time's up")
            .setContentText(timers.ringing.value.joinToString(", ") { it.name })
            .setSmallIcon(R.mipmap.ic_launcher)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openScreen)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(waiting)
            .apply {
                if (!waiting) {
                    setFullScreenIntent(openScreen, true)
                    setDeleteIntent(stop)
                }
            }
            .addAction(0, "Stop", stop)
            .build()
    }

    companion object {
        private const val ACTION_STOP = "STOP"
        private const val CHANNEL_ID = "timers"

        private fun intent(context: Context) = Intent(context, TimerService::class.java)

        fun start(context: Context) {
            context.getchoasapApp.stayAwake.untilSoundStarts()
            ContextCompat.startForegroundService(context, intent(context))
        }
    }
}
