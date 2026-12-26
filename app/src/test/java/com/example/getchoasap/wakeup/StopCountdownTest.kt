package com.example.getchoasap.wakeup

import org.junit.Assert.assertEquals
import org.junit.Test

class StopCountdownTest {
    private val wait = StopCountdown()

    @Test
    fun itStandsAtThirtySecondsUntilItBegins() {
        assertEquals(30_000L, wait.remaining(500_000))
    }

    @Test
    fun itCountsDownOnceItBegins() {
        wait.resume(100_000)
        assertEquals(20_000L, wait.remaining(110_000))
    }

    @Test
    fun itNeverGoesBelowZero() {
        wait.resume(100_000)
        assertEquals(0L, wait.remaining(130_000))
        assertEquals(0L, wait.remaining(200_000))
    }

    @Test
    fun timeAwayFromTheScreenDoesNotCount() {
        wait.resume(100_000)
        wait.pause(110_000)
        assertEquals(20_000L, wait.remaining(170_000))
    }

    @Test
    fun itGoesOnWhereItWasAfterAPause() {
        wait.resume(100_000)
        wait.pause(110_000)
        wait.resume(170_000)
        assertEquals(15_000L, wait.remaining(175_000))
    }

    @Test
    fun resumingTwiceKeepsTheTimeAlreadyCounted() {
        wait.resume(100_000)
        wait.resume(110_000)
        assertEquals(15_000L, wait.remaining(115_000))
    }

    @Test
    fun pausingTwiceCountsTheTimeOnce() {
        wait.resume(100_000)
        wait.pause(110_000)
        wait.pause(120_000)
        assertEquals(20_000L, wait.remaining(120_000))
    }
}
