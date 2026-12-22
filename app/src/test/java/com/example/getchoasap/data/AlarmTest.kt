package com.example.getchoasap.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek

class AlarmTest {
    @Test
    fun timeAndPeriodAreSeparateOnATwelveHourClock() {
        assertEquals("12:00" to "AM", timeAndPeriodAt(0, 0))
        assertEquals("07:05" to "AM", timeAndPeriodAt(7, 5))
        assertEquals("12:00" to "PM", timeAndPeriodAt(12, 0))
        assertEquals("11:45" to "PM", timeAndPeriodAt(23, 45))
    }

    @Test
    fun repeatDaysAreNamedInWeekOrder() {
        val weekend = setOf(DayOfWeek.SUNDAY, DayOfWeek.SATURDAY)
        assertEquals("Once", Alarm(hour = 7).repeatText)
        assertEquals("Sat, Sun", Alarm(hour = 7, days = weekend).repeatText)
        assertEquals("Every day", Alarm(hour = 7, days = DayOfWeek.values().toSet()).repeatText)
    }

    @Test
    fun detailsPutTheLabelBeforeTheRepeatDays() {
        val monday = setOf(DayOfWeek.MONDAY)
        assertEquals("meds, Mon", Alarm(hour = 7, label = "meds", days = monday).details)
        assertEquals("Mon", Alarm(hour = 7, days = monday).details)
    }

    private fun timeAndPeriodAt(hour: Int, minute: Int): Pair<String, String> {
        val alarm = Alarm(hour = hour, minute = minute)
        return alarm.timeText to alarm.period
    }
}
