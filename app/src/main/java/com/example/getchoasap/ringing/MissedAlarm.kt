package com.example.getchoasap.ringing

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.getchoasap.R
import com.example.getchoasap.data.Alarm
import com.example.getchoasap.openAppIntent

private const val CHANNEL_ID = "missed"
private const val NOTIFICATION_ID = 2

fun showMissedAlarm(context: Context, alarm: Alarm) {
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel(CHANNEL_ID, "Missed alarms", NotificationManager.IMPORTANCE_DEFAULT)
    )
    val time = "${alarm.timeText} ${alarm.period}"
    manager.notify(
        NOTIFICATION_ID,
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Missed alarm")
            .setContentText(listOfNotNull(time, alarm.label).joinToString(", "))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
    )
}
