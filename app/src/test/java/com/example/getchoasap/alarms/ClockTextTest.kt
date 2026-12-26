package com.example.getchoasap.alarms

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ClockTextTest {
    @Test
    fun hourAndMinuteUseTwoDigitsOnATwelveHourClock() {
        assertEquals("12:00", hourAndMinuteAt(0, 0))
        assertEquals("08:05", hourAndMinuteAt(8, 5))
        assertEquals("12:30", hourAndMinuteAt(12, 30))
        assertEquals("07:54", hourAndMinuteAt(19, 54))
    }

    @Test
    fun periodChangesAtMidnightAndNoon() {
        assertEquals("AM", periodAt(0, 0))
        assertEquals("AM", periodAt(11, 59))
        assertEquals("PM", periodAt(12, 0))
        assertEquals("PM", periodAt(23, 59))
    }

    @Test
    fun dateShowsShortDayAndMonth() {
        assertEquals("Tue, Dec 22", dateOn(2026, 12, 22))
        assertEquals("Fri, Jan 1", dateOn(2027, 1, 1))
    }

    private fun hourAndMinuteAt(hour: Int, minute: Int): String {
        val text = clockTextOf(LocalDateTime.of(2026, 12, 22, hour, minute))
        return "${text.hour}:${text.minute}"
    }

    private fun periodAt(hour: Int, minute: Int): String =
        clockTextOf(LocalDateTime.of(2026, 12, 22, hour, minute)).period

    private fun dateOn(year: Int, month: Int, day: Int): String =
        clockTextOf(LocalDateTime.of(year, month, day, 8, 20)).date
}
