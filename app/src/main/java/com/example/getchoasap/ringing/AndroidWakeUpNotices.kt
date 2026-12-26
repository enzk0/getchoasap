package com.example.getchoasap.ringing

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.text.format.DateFormat
import androidx.core.app.NotificationCompat
import com.example.getchoasap.R
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.system.NotificationIds
import com.example.getchoasap.system.openAppIntent
import com.example.getchoasap.wakeup.WakeUpNotices
import java.util.Date

private const val MISSED_CHANNEL_ID = "missed"
private const val QUIET_CHANNEL_ID = "quiet"

class AndroidWakeUpNotices(private val context: Context) : WakeUpNotices {
    private val manager = context.getSystemService(NotificationManager::class.java)

    override fun quietUntil(nextRingAt: Long) {
        createChannel(QUIET_CHANNEL_ID, "Snoozed alarms", NotificationManager.IMPORTANCE_LOW)
        val time = DateFormat.getTimeFormat(context).format(Date(nextRingAt))
        val ringNow = PendingIntent.getActivity(
            context, 2, AlarmActivity.ringNowIntent(context), PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(
            NotificationIds.ALARM_SNOOZED,
            NotificationCompat.Builder(context, QUIET_CHANNEL_ID)
                .setContentTitle("Rings again at $time")
                .setContentText("Tap to do the challenge now")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(ringNow)
                .setOngoing(true)
                .build()
        )
    }

    override fun clear() {
        manager.cancel(NotificationIds.ALARM_SNOOZED)
    }

    override fun missed(alarm: Alarm) {
        createChannel(MISSED_CHANNEL_ID, "Missed alarms", NotificationManager.IMPORTANCE_DEFAULT)
        val time = "${alarm.timeText} ${alarm.period}"
        manager.notify(
            NotificationIds.ALARM_MISSED,
            NotificationCompat.Builder(context, MISSED_CHANNEL_ID)
                .setContentTitle("Missed alarm")
                .setContentText(listOfNotNull(time, alarm.label).joinToString(", "))
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(openAppIntent(context))
                .setAutoCancel(true)
                .build()
        )
    }

    private fun createChannel(id: String, name: String, importance: Int) {
        manager.createNotificationChannel(NotificationChannel(id, name, importance))
    }
}
