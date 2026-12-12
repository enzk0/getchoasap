package com.example.getchoasap

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime

class AlarmOperationsTest {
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
    fun scrollingForwardPastTwelveSwitchesPeriod() {
        assertEquals(12, flipPeriodAtTwelve(11, 0))
        assertEquals(0, flipPeriodAtTwelve(23, 12))
    }

    @Test
    fun scrollingBackPastTwelveSwitchesPeriod() {
        assertEquals(23, flipPeriodAtTwelve(0, 11))
        assertEquals(11, flipPeriodAtTwelve(12, 23))
    }

    @Test
    fun otherChangesKeepThePickedHour() {
        assertEquals(11, flipPeriodAtTwelve(10, 11))
        assertEquals(15, flipPeriodAtTwelve(3, 15))
        assertEquals(12, flipPeriodAtTwelve(12, 12))
    }

    @Test
    fun timeIsShownWithAmAndPm() {
        assertEquals("12:00 am", Alarm(hour = 0).formatTime())
        assertEquals("07:05 am", Alarm(hour = 7, minute = 5).formatTime())
        assertEquals("12:00 pm", Alarm(hour = 12).formatTime())
        assertEquals("11:45 pm", Alarm(hour = 23, minute = 45).formatTime())
    }
}
