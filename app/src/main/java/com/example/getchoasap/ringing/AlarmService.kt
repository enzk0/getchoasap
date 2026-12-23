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
import com.example.getchoasap.getchoasapApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmService : Service() {
    private val sound = AlarmSound(this)
    private val getcho by lazy { getchoasapApp.getcho }
    private val scope = MainScope()
    private var waitForEnd: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            getcho.stop()
            stopSelf(startId)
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
        startForeground(NOTIFICATION_ID, notification)

        sound.start()
        stopWhenGetchoEnds(startId)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sound.stop()
        if (waitForEnd?.isActive == true) getcho.stop()
        scope.cancel()
        super.onDestroy()
    }

    private fun stopWhenGetchoEnds(startId: Int) {
        waitForEnd?.cancel()
        waitForEnd = scope.launch {
            getcho.alarm.first { alarm -> alarm == null }
            stopSelf(startId)
        }
    }

    companion object {
        private const val ACTION_STOP = "STOP"
        private const val CHANNEL_ID = "alarm"
        private const val NOTIFICATION_ID = 1

        private fun intent(context: Context) = Intent(context, AlarmService::class.java)

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, intent(context))
        }
    }
}
