package com.example.getchoasap

import android.app.Application
import android.content.Context
import androidx.core.net.toUri
import androidx.room.Room
import com.example.getchoasap.data.AlarmDatabase
import com.example.getchoasap.data.alarm.AlarmRepository
import com.example.getchoasap.ringing.AlarmReceiver
import com.example.getchoasap.ringing.AndroidWakeUpNotices
import com.example.getchoasap.schedule.AndroidAlarmClock
import com.example.getchoasap.schedule.AndroidNextRingClock
import com.example.getchoasap.sound.OwnRingtones
import com.example.getchoasap.stopwatch.StopwatchRepository
import com.example.getchoasap.system.PhoneTime
import com.example.getchoasap.system.StayAwake
import com.example.getchoasap.timer.TimerReceiver
import com.example.getchoasap.timer.TimerRepository
import com.example.getchoasap.wakeup.WakeUp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class GetchoasapApp : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, AlarmDatabase::class.java, "alarms.db")
            .fallbackToDestructiveMigrationFrom(true, 1)
            .build()
    }
    val alarmRepository by lazy {
        AlarmRepository(database.alarmDao(), AndroidAlarmClock(this, AlarmReceiver::class.java))
    }
    val wakeUp by lazy {
        WakeUp(
            dao = database.wakeUpDao(),
            nextRing = AndroidNextRingClock(this),
            notices = AndroidWakeUpNotices(this)
        )
    }
    val stayAwake by lazy { StayAwake(this) }
    val phoneTime by lazy { PhoneTime(this) }
    val stopwatchRepository by lazy { StopwatchRepository(database.stopwatchDao(), phoneTime::now) }
    val timerRepository by lazy {
        TimerRepository(
            dao = database.timerDao(),
            clock = AndroidAlarmClock(this, TimerReceiver::class.java),
            alarmRings = wakeUp.ring.map { ring -> ring != null },
            now = phoneTime::now
        )
    }
    val ownRingtones by lazy { OwnRingtones(noBackupFilesDir.resolve("ringtones")) }

    suspend fun restore() {
        alarmRepository.restoreAll()
        wakeUp.restore()
        timerRepository.restore()
    }

    suspend fun deleteUnusedRingtones() = withContext(Dispatchers.IO) {
        val snoozed = database.wakeUpDao().get()?.alarm
        val used = (alarmRepository.alarms.first() + listOfNotNull(snoozed)).mapNotNull { alarm -> alarm.ringtone?.toUri()?.lastPathSegment }
        ownRingtones.deleteUnused(used.toSet())
    }
}

val Context.getchoasapApp: GetchoasapApp
    get() = applicationContext as GetchoasapApp
