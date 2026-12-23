package com.example.getchoasap.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Entity
data class Alarm(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hour: Int,
    val minute: Int = 0,
    val label: String? = null,
    val enabled: Boolean = true,
    val days: Set<DayOfWeek> = emptySet(),
    @ColumnInfo(defaultValue = "MOTION")
    val challenge: ChallengeChoice = ChallengeChoice.MOTION,
    val ringtone: String? = null,
) {
    init {
        require(hour in 0..23) { "hour must be 0..23, was $hour" }
        require(minute in 0..59) { "minute must be 0..59, was $minute" }
    }

    val timeText: String
        get() {
            val hourOnClock = if (hour % 12 == 0) 12 else hour % 12
            return "%02d:%02d".format(Locale.US, hourOnClock, minute)
        }

    val period: String
        get() = if (hour < 12) "AM" else "PM"

    val repeatText: String
        get() = when (days.size) {
            0 -> "Once"
            7 -> "Every day"
            else -> days.sorted().joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.US) }
        }
}

enum class ChallengeChoice { MOTION, MATH, RANDOM }
