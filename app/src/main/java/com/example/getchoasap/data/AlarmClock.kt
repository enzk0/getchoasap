package com.example.getchoasap.data

import java.time.LocalDateTime

interface AlarmClock {
    fun set(id: Int, triggerAtMillis: Long)
    fun cancel(id: Int)
}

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
