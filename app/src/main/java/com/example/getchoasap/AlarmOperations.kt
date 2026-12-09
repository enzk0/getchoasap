package com.example.getchoasap

import java.time.LocalDateTime

fun nextTrigger(alarm: Alarm, now: LocalDateTime): LocalDateTime {
    val alarmDate = now.toLocalDate().atTime(alarm.hour, alarm.minute)
    return if (alarmDate.isAfter(now)) alarmDate else alarmDate.plusDays(1)
}
