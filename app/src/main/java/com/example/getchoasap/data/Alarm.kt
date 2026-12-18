package com.example.getchoasap.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek

@Entity
data class Alarm(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hour: Int,
    val minute: Int = 0,
    val label: String? = null,
    val enabled: Boolean = true,
    val days: Set<DayOfWeek> = emptySet(),
) {
    init {
        require(hour in 0..23) { "hour must be 0..23, was $hour" }
        require(minute in 0..59) { "minute must be 0..59, was $minute" }
    }

    val minutesOfDay: Int
        get() = hour * 60 + minute

    fun formatTime(): String {
        val hourOnClock = if (hour % 12 == 0) 12 else hour % 12
        val period = if (hour < 12) "am" else "pm"
        return "%02d:%02d %s".format(hourOnClock, minute, period)
    }

    fun describe(): String {
        val time = formatTime()
        val baseText = label?.let { "$time – $it" } ?: time
        if (days.isEmpty()){
            return "$baseText"
        } else {
            val daysText = days.sorted().joinToString(", ") { it.name.take(3) }
            return "$baseText $daysText"
        }
    }
}