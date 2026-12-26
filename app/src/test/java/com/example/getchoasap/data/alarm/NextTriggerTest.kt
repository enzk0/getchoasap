package com.example.getchoasap.data.alarm

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime

class NextTriggerTest {
    private val sevenAm = Alarm(hour = 7, minute = 0)

    @Test
    fun alarmStillAheadRingsToday() {
        val now = LocalDateTime.of(2026, 12, 9, 6, 0)
        val result = nextTrigger(sevenAm, now)

        assertEquals(LocalDateTime.of(2026, 12, 9, 7, 0), result)
    }

    @Test
    fun alarmAlreadyPassedRingsTomorrow() {
        val now = LocalDateTime.of(2026, 12, 9, 23, 30)
        val result = nextTrigger(sevenAm, now)

        assertEquals(LocalDateTime.of(2026, 12, 10, 7, 0), result)
    }

    @Test
    fun alarmExactlyNowRingsTomorrow() {
        val now = LocalDateTime.of(2026, 12, 9, 7, 0)
        val result = nextTrigger(sevenAm, now)

        assertEquals(LocalDateTime.of(2026, 12, 10, 7, 0), result)
    }

    @Test
    fun fridayAlarmOnWednesdayRingsFriday() {
        val fridays = Alarm(hour = 7, days = setOf(DayOfWeek.FRIDAY))
        val now = LocalDateTime.of(2026, 12, 9, 6, 0)

        val result = nextTrigger(fridays, now)

        assertEquals(LocalDateTime.of(2026, 12, 11, 7, 0), result)
    }

    @Test
    fun weeklyAlarmAlreadyPassedTodayRingsNextWeek() {
        val wednesdays = Alarm(hour = 7, days = setOf(DayOfWeek.WEDNESDAY))
        val now = LocalDateTime.of(2026, 12, 9, 8, 0)

        val result = nextTrigger(wednesdays, now)

        assertEquals(LocalDateTime.of(2026, 12, 16, 7, 0), result)
    }
}
