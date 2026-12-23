package com.example.getchoasap.data

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.time.DayOfWeek
import java.time.LocalDateTime

@Database(
    entities = [Alarm::class, HistoryEntry::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 2, to = 3)]
)
@TypeConverters(Converters::class)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun historyDao(): HistoryDao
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
}
