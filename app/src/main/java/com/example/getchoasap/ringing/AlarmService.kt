package com.example.getchoasap.ringing

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.getchoasap.R
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.sound.AlarmSound
import com.example.getchoasap.sound.risingVolume
import com.example.getchoasap.system.NotificationIds
import com.example.getchoasap.wakeup.Ring
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmService : Service() {
    private val sound = AlarmSound(this)
    private val wakeUp by lazy { getchoasapApp.wakeUp }
    private val scope = MainScope()
    private var waitForEnd: Job? = null
    private var soundJob: Job? = null
    private var giveUpJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NotificationIds.ALARM_RINGS, notification(quiet = intent?.action != null))
        val ring = wakeUp.ring.value
        if (ring != null && intent?.action == ACTION_SNOOZE) scope.launch { wakeUp.snooze(ring) }
        if (ring != null && soundJob == null) soundJob = scope.launch { playSound(ring) }
        if (giveUpJob == null) giveUpJob = scope.launch { giveUpInTime() }
        stopWhenWakeUpEnds(startId)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sound.stop()
        if (waitForEnd?.isActive == true) wakeUp.interrupt()
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun playSound(ring: Ring) {
        val startedAt = SystemClock.elapsedRealtime()
        fun volumeNow() = if (ring.isFirst) risingVolume(SystemClock.elapsedRealtime() - startedAt) else 1f
        var volume = volumeNow()
        sound.setVolume(volume)
        sound.start(ring.alarm.ringtone)
        while (volume < 1f) {
            delay(250)
            volume = volumeNow()
            sound.setVolume(volume)
        }
    }

    private suspend fun giveUpInTime() {
        wakeUp.ring.filterNotNull().collectLatest { ring ->
            while (ring.untilGiveUp(SystemClock.elapsedRealtime()) > 0) delay(1_000)
            wakeUp.giveUp(ring)
        }
    }

    private fun notification(quiet: Boolean): Notification {
        val channel = NotificationChannel(CHANNEL_ID, "Alarms", NotificationManager.IMPORTANCE_HIGH)
        channel.setSound(null, null)
        val manager = getSystemService(NotificationManager::class.java)
        manager.deleteNotificationChannel(OLD_CHANNEL_ID)
        manager.createNotificationChannel(channel)

        val showAgain = PendingIntent.getService(
            this, 0, intent(this).setAction(ACTION_SHOW_QUIETLY), PendingIntent.FLAG_IMMUTABLE
        )
        val snooze = PendingIntent.getService(
            this, 0, intent(this).setAction(ACTION_SNOOZE), PendingIntent.FLAG_IMMUTABLE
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
            .apply { if ((wakeUp.ring.value?.snoozesLeft ?: 0) > 0) addAction(0, "Snooze", snooze) }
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
        private const val ACTION_SHOW_QUIETLY = "SHOW_QUIETLY"
        private const val ACTION_SNOOZE = "SNOOZE"
        private const val CHANNEL_ID = "ringing"
        private const val OLD_CHANNEL_ID = "alarm"

        private fun intent(context: Context) = Intent(context, AlarmService::class.java)

        fun start(context: Context, quietly: Boolean = false) {
            val action = if (quietly) ACTION_SHOW_QUIETLY else null
            context.getchoasapApp.stayAwake.untilSoundStarts()
            ContextCompat.startForegroundService(context, intent(context).setAction(action))
        }
    }
}
