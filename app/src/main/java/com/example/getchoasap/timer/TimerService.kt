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
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.sound.AlarmSound
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val RING_LENGTH_MS = 5 * 60_000L

class TimerService : Service() {
    private val sound = AlarmSound(this)
    private val timers by lazy { getchoasapApp.timers }
    private val wakeUp by lazy { getchoasapApp.wakeUp }
    private val scope = MainScope()
    private var soundJob: Job? = null
    private var waitForEnd: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, notification())
        if (intent?.action == ACTION_STOP) scope.launch { timers.stopRinging() }
        if (soundJob == null) {
            soundJob = scope.launch { playUnlessAlarmRings() }
            scope.launch { goQuietInTime() }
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

    private suspend fun playUnlessAlarmRings() {
        combine(timers.ringing, wakeUp.ring) { ringing, alarm -> ringing.isNotEmpty() && alarm == null }
            .distinctUntilChanged()
            .collect { play -> if (play) sound.start() else sound.stop() }
    }

    private suspend fun goQuietInTime() {
        timers.ringing.collectLatest { ringing ->
            if (ringing.isNotEmpty()) {
                delay(RING_LENGTH_MS)
                timers.beQuiet()
            }
        }
    }

    private fun stopWhenQuiet(startId: Int) {
        waitForEnd?.cancel()
        waitForEnd = scope.launch {
            timers.ringing.first { it.isEmpty() }
            stopSelf(startId)
        }
    }

    private fun notification(): Notification {
        val channel = NotificationChannel(CHANNEL_ID, "Timers", NotificationManager.IMPORTANCE_HIGH)
        channel.setSound(null, null)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val openScreen = PendingIntent.getActivity(
            this, 3, TimerActivity.intent(this), PendingIntent.FLAG_IMMUTABLE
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
            .apply { if (wakeUp.ring.value == null) setFullScreenIntent(openScreen, true) }
            .addAction(0, "Stop", stop)
            .build()
    }

    companion object {
        private const val ACTION_STOP = "STOP"
        private const val CHANNEL_ID = "timers"
        private const val NOTIFICATION_ID = 4

        private fun intent(context: Context) = Intent(context, TimerService::class.java)

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, intent(context))
        }
    }
}
