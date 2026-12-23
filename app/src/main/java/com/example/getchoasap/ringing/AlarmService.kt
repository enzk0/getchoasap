package com.example.getchoasap.ringing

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
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmService : Service() {
    private val sound = AlarmSound(this)
    private val wakeUp by lazy { getchoasapApp.wakeUp }
    private val scope = MainScope()
    private var waitForEnd: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, notification(quiet = intent?.action == ACTION_SHOW_AGAIN))
        if (wakeUp.ring.value != null) sound.start()
        stopWhenWakeUpEnds(startId)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sound.stop()
        if (waitForEnd?.isActive == true) wakeUp.stop()
        scope.cancel()
        super.onDestroy()
    }

    private fun notification(quiet: Boolean): Notification {
        val channel = NotificationChannel(CHANNEL_ID, "Alarms", NotificationManager.IMPORTANCE_HIGH)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val showAgain = PendingIntent.getService(
            this, 0, intent(this).setAction(ACTION_SHOW_AGAIN), PendingIntent.FLAG_IMMUTABLE
        )
        val openScreen = PendingIntent.getActivity(
            this, 1, AlarmActivity.intent(this), PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Alarm")
            .setContentText("Tap to open the challenge")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openScreen)
            .setFullScreenIntent(openScreen, true)
            .setDeleteIntent(showAgain)
            .setSilent(quiet)
            .build()
    }

    private fun stopWhenWakeUpEnds(startId: Int) {
        waitForEnd?.cancel()
        waitForEnd = scope.launch {
            wakeUp.ring.first { ring -> ring == null }
            stopSelf(startId)
        }
    }

    companion object {
        private const val ACTION_SHOW_AGAIN = "SHOW_AGAIN"
        private const val CHANNEL_ID = "alarm"
        private const val NOTIFICATION_ID = 1

        private fun intent(context: Context) = Intent(context, AlarmService::class.java)

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, intent(context))
        }
    }
}
