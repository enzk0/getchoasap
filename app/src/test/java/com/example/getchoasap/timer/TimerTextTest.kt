package com.example.getchoasap.timer

import com.example.getchoasap.data.time.Timer
import org.junit.Assert.assertEquals
import org.junit.Test

class TimerTextTest {
    @Test
    fun itShowsMinutesAndSeconds() {
        assertEquals("05:00", timerTextOf(300_000))
        assertEquals("00:00", timerTextOf(0))
    }

    @Test
    fun aStartedSecondStillCounts() {
        assertEquals("00:01", timerTextOf(1))
        assertEquals("05:00", timerTextOf(299_001))
    }

    @Test
    fun hoursAppearFromAnHour() {
        assertEquals("1:00:00", timerTextOf(3_600_000))
        assertEquals("59:59", timerTextOf(3_599_000))
    }

    @Test
    fun typedDigitsFillFromTheSeconds() {
        assertEquals(0L, lengthOf(""))
        assertEquals(5_000L, lengthOf("5"))
        assertEquals(90_000L, lengthOf("130"))
        assertEquals(3_723_000L, lengthOf("10203"))
    }

    @Test
    fun moreThanFiftyNineSecondsIsAllowed() {
        assertEquals(90_000L, lengthOf("90"))
    }

    @Test
    fun aTimerWithoutALabelIsNamedAfterItsLength() {
        assertEquals("05:00 timer", Timer(lengthMs = 300_000).name)
        assertEquals("Tea", Timer(lengthMs = 300_000, label = "Tea").name)
    }
}
