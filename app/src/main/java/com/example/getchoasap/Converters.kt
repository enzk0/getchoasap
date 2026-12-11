package com.example.getchoasap

import androidx.room.TypeConverter
import java.time.DayOfWeek

class Converters {
    @TypeConverter
    fun fromDays(days: Set<DayOfWeek>): String = days.joinToString(",") { it.name }

    @TypeConverter
    fun toDays(text: String): Set<DayOfWeek> =
        if (text.isEmpty()) emptySet() else text.split(",").map { DayOfWeek.valueOf(it) }.toSet()
}