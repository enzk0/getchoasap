package com.example.getchoasap.data

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZonedDateTime
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.data.alarm.AlarmDao
import com.example.getchoasap.data.time.Stopwatch
import com.example.getchoasap.data.time.StopwatchDao
import com.example.getchoasap.data.time.Timer
import com.example.getchoasap.data.time.TimerDao
import com.example.getchoasap.data.wakeup.HistoryEntry
import com.example.getchoasap.data.wakeup.SavedWakeUp
import com.example.getchoasap.data.wakeup.WakeUpDao

@Database(
    entities = [Alarm::class, HistoryEntry::class, SavedWakeUp::class, Stopwatch::class, Timer::class],
    version = 9,
    autoMigrations = [
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9)
    ]
)
@TypeConverters(Converters::class)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun wakeUpDao(): WakeUpDao
    abstract fun stopwatchDao(): StopwatchDao
    abstract fun timerDao(): TimerDao
}

class Converters {
    @TypeConverter
    fun fromDays(days: Set<DayOfWeek>): String = days.joinToString(",") { it.name }

    @TypeConverter
    fun toDays(text: String): Set<DayOfWeek> =
        if (text.isEmpty()) emptySet() else text.split(",").map { DayOfWeek.valueOf(it) }.toSet()

    @TypeConverter
    fun fromDateTime(time: LocalDateTime): String = time.toString()

    @TypeConverter
    fun toDateTime(text: String): LocalDateTime = LocalDateTime.parse(text)

    @TypeConverter
    fun fromZonedDateTime(time: ZonedDateTime): String = time.toString()

    @TypeConverter
    fun toZonedDateTime(text: String): ZonedDateTime = ZonedDateTime.parse(text)

    @TypeConverter
    fun fromTimes(times: List<Long>): String = times.joinToString(",")

    @TypeConverter
    fun toTimes(text: String): List<Long> = if (text.isEmpty()) emptyList() else text.split(",").map { it.toLong() }
}
