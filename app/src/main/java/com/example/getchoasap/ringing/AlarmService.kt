package com.example.getchoasap.ringing

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.getchoasap.R

class AlarmService : Service() {
    private var player: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopSelf()
            return START_NOT_STICKY
        }

        val channel = NotificationChannel("alarm", "Alarms", NotificationManager.IMPORTANCE_HIGH)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val stop = Intent(this@AlarmService, AlarmService::class.java).setAction("STOP")
        val stopPending = PendingIntent.getService(this@AlarmService, 0, stop, PendingIntent.FLAG_IMMUTABLE)

        val openScreen = Intent(this@AlarmService, AlarmActivity::class.java)
        val openScreenPending = PendingIntent.getActivity(this@AlarmService, 1, openScreen, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, "alarm")
            .setContentTitle("Alarm")
            .setSmallIcon(R.mipmap.ic_launcher)
            .addAction(0, "Stop", stopPending)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openScreenPending)
            .setFullScreenIntent(openScreenPending, true)
            .build()
        startForeground(1, notification)

        if (player != null) return START_NOT_STICKY

        player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
            )
            setDataSource(this@AlarmService, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            isLooping = true
            prepare()
            start()
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
