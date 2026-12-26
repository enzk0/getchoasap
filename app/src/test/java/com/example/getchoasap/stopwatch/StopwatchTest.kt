package com.example.getchoasap.stopwatch

import org.junit.Assert.assertEquals
import org.junit.Test

class StopwatchTest {
    private val new = Stopwatch()

    @Test
    fun itStandsAtZeroUntilItStarts() {
        assertEquals(0L, new.elapsed(500_000))
    }

    @Test
    fun itCountsFromTheMomentItStarts() {
        val running = new.start(100_000)
        assertEquals(12_345L, running.elapsed(112_345))
    }

    @Test
    fun aPauseHoldsTheTime() {
        val paused = new.start(100_000).pause(110_000)
        assertEquals(10_000L, paused.elapsed(900_000))
    }

    @Test
    fun itGoesOnWhereItWasAfterAPause() {
        val running = new.start(100_000).pause(110_000).start(200_000)
        assertEquals(13_000L, running.elapsed(203_000))
    }

    @Test
    fun startingTwiceKeepsTheTime() {
        val running = new.start(100_000).start(105_000)
        assertEquals(8_000L, running.elapsed(108_000))
    }

    @Test
    fun aLapLastsFromTheLapBeforeIt() {
        val running = new.start(100_000).lap(104_000).lap(110_000)
        assertEquals(
            listOf(
                Lap(number = 1, lengthMs = 4_000, endedAtMs = 4_000),
                Lap(number = 2, lengthMs = 6_000, endedAtMs = 10_000)
            ),
            running.laps
        )
        assertEquals(12_000L, running.elapsed(112_000))
    }

    @Test
    fun aPauseIsNotPartOfALap() {
        val running = new.start(100_000).lap(104_000).pause(105_000).start(200_000).lap(203_000)
        assertEquals(Lap(number = 2, lengthMs = 4_000, endedAtMs = 8_000), running.laps.last())
    }

    @Test
    fun aPausedStopwatchTakesNoLap() {
        val paused = new.start(100_000).pause(105_000).lap(106_000)
        assertEquals(emptyList<Lap>(), paused.laps)
    }
}
