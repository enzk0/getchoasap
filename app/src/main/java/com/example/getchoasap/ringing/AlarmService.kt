package com.example.getchoasap.ringing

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AlarmService : Service() {
    private val sound = AlarmSound(this)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val channel = NotificationChannel(CHANNEL_ID, "Alarms", NotificationManager.IMPORTANCE_HIGH)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val stop = intent(this).setAction(ACTION_STOP)
        val stopPending = PendingIntent.getService(this@AlarmService, 0, stop, PendingIntent.FLAG_IMMUTABLE)

        val openScreen = AlarmActivity.intent(this)
        val openScreenPending = PendingIntent.getActivity(this@AlarmService, 1, openScreen, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Alarm")
            .setSmallIcon(R.mipmap.ic_launcher)
            .addAction(0, "Stop", stopPending)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openScreenPending)
            .setFullScreenIntent(openScreenPending, true)
            .build()
        _ringing.value = true
        startForeground(NOTIFICATION_ID, notification)

        sound.start()

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sound.stop()
        _ringing.value = false
        super.onDestroy()
    }

    companion object {
        private const val ACTION_STOP = "STOP"
        private const val CHANNEL_ID = "alarm"
        private const val NOTIFICATION_ID = 1

        private val _ringing = MutableStateFlow(false)
        val ringing: StateFlow<Boolean> = _ringing.asStateFlow()

        private fun intent(context: Context) = Intent(context, AlarmService::class.java)

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, intent(context))
        }

        fun stop(context: Context) {
            context.stopService(intent(context))
        }
    }
}
