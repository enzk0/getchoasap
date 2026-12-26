package com.example.getchoasap.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Test

class StopwatchTextTest {
    @Test
    fun zeroShowsEveryPlace() {
        assertEquals("00:00.00", stopwatchTextOf(0))
    }

    @Test
    fun itShowsMinutesSecondsAndHundredths() {
        assertEquals("01:05.07", stopwatchTextOf(65_070))
    }

    @Test
    fun aHundredthOnlyShowsOnceItHasPassed() {
        assertEquals("00:59.99", stopwatchTextOf(59_999))
    }

    @Test
    fun hoursAppearAfterAnHour() {
        assertEquals("59:59.00", stopwatchTextOf(3_599_000))
        assertEquals("1:00:00.00", stopwatchTextOf(3_600_000))
    }
}
