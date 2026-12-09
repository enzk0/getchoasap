package com.example.getchoasap

import org.junit.Assert.assertEquals
import org.junit.Test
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
}
