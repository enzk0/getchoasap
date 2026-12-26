package com.example.getchoasap.data.alarm

import java.time.LocalDateTime

fun nextTrigger(alarm: Alarm, now: LocalDateTime): LocalDateTime {
    val today = now.toLocalDate().atTime(alarm.hour, alarm.minute)
    return (0L..7L)
        .map { today.plusDays(it) }
        .first { it.isAfter(now) && (alarm.days.isEmpty() || it.dayOfWeek in alarm.days) }
}
