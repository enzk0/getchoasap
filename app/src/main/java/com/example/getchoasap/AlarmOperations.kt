package com.example.getchoasap

import java.time.LocalDateTime

fun nextTrigger(alarm: Alarm, now: LocalDateTime): LocalDateTime {
    val alarmDate = now.toLocalDate().atTime(alarm.hour, alarm.minute)
    if (alarm.days.isEmpty()) {
        return if (alarmDate.isAfter(now)) alarmDate else alarmDate.plusDays(1)
    } else {
        for (i in 0..7){
            val candidate = alarmDate.plusDays(i.toLong())
            if (candidate.isAfter(now) && candidate.dayOfWeek in alarm.days ){
                return candidate
            }
        }
        return alarmDate.plusDays(7)
    }
}

fun flipPeriodAtTwelve(previousHour: Int, currentHour: Int): Int {
    val start = previousHour % 12
    val step = (currentHour % 12 - start + 18) % 12 - 6
    val crossedTwelve = start + step !in 0..11
    val samePeriod = previousHour / 12 == currentHour / 12
    return if (crossedTwelve && samePeriod) (currentHour + 12) % 24 else currentHour
}
