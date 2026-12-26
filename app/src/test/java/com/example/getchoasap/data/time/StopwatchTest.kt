package com.example.getchoasap.data.time

import org.junit.Assert.assertEquals
import org.junit.Test

class StopwatchTest {
    private val new = Stopwatch()

    private fun at(ms: Long) = Moment(elapsedMs = ms, wallMs = ms, bootCount = 1)

    @Test
    fun itStandsAtZeroUntilItStarts() {
        assertEquals(0L, new.elapsed(at(500_000)))
    }

    @Test
    fun itCountsFromTheMomentItStarts() {
        val running = new.start(at(100_000))
        assertEquals(12_345L, running.elapsed(at(112_345)))
    }

    @Test
    fun aPauseHoldsTheTime() {
        val paused = new.start(at(100_000)).pause(at(110_000))
        assertEquals(10_000L, paused.elapsed(at(900_000)))
    }

    @Test
    fun itGoesOnWhereItWasAfterAPause() {
        val running = new.start(at(100_000)).pause(at(110_000)).start(at(200_000))
        assertEquals(13_000L, running.elapsed(at(203_000)))
    }

    @Test
    fun startingTwiceKeepsTheTime() {
        val running = new.start(at(100_000)).start(at(105_000))
        assertEquals(8_000L, running.elapsed(at(108_000)))
    }

    @Test
    fun aLapLastsFromTheLapBeforeIt() {
        val running = new.start(at(100_000)).lap(at(104_000)).lap(at(110_000))
        assertEquals(
            listOf(
                Lap(number = 1, lengthMs = 4_000, endedAtMs = 4_000),
                Lap(number = 2, lengthMs = 6_000, endedAtMs = 10_000)
            ),
            running.laps
        )
        assertEquals(12_000L, running.elapsed(at(112_000)))
    }

    @Test
    fun aPauseIsNotPartOfALap() {
        val running = new.start(at(100_000)).lap(at(104_000)).pause(at(105_000)).start(at(200_000)).lap(at(203_000))
        assertEquals(Lap(number = 2, lengthMs = 4_000, endedAtMs = 8_000), running.laps.last())
    }

    @Test
    fun aPausedStopwatchTakesNoLap() {
        val paused = new.start(at(100_000)).pause(at(105_000)).lap(at(106_000))
        assertEquals(emptyList<Lap>(), paused.laps)
    }
}
