package com.example.getchoasap.timer

import com.example.getchoasap.data.Moment
import com.example.getchoasap.data.Timer
import com.example.getchoasap.data.TestAlarmClock
import com.example.getchoasap.data.TestTimerDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val MINUTE = 60_000L

class TimersTest {
    private val dao = TestTimerDao()
    private val clock = TestAlarmClock()
    private var now = Moment(elapsedMs = 500_000, wallMs = 1_000_000_000, bootCount = 1)
    private val timers = newProcess()

    private fun newProcess() = Timers(dao, clock) { now }

    private fun timePasses(ms: Long) {
        now = now.copy(elapsedMs = now.elapsedMs + ms, wallMs = now.wallMs + ms)
    }

    private suspend fun timer(id: Int): Timer = timers.timers.first().single { it.id == id }

    private fun ringingIds() = timers.ringing.value.map { it.id }

    @Test
    fun aNewTimerStartsAtOnceAndIsBooked() = runTest {
        timers.add(5 * MINUTE, "Tea")
        assertEquals("Tea", timer(1).label)
        assertEquals(mapOf(1 to 1_000_300_000L), clock.scheduled)
        timePasses(MINUTE)
        assertEquals(4 * MINUTE, timer(1).remaining(now))
    }

    @Test
    fun severalTimersRunSideBySide() = runTest {
        timers.add(5 * MINUTE)
        timePasses(MINUTE)
        timers.add(2 * MINUTE)
        assertEquals(mapOf(1 to 1_000_300_000L, 2 to 1_000_180_000L), clock.scheduled)
    }

    @Test
    fun aPausedTimerHoldsItsTimeAndHasNoBooking() = runTest {
        timers.add(5 * MINUTE)
        timePasses(MINUTE)
        timers.pause(1)
        timePasses(10 * MINUTE)
        assertEquals(4 * MINUTE, timer(1).remaining(now))
        assertEquals(emptyMap<Int, Long>(), clock.scheduled)
    }

    @Test
    fun aTimerGoesOnWhereItWasAfterAPause() = runTest {
        timers.add(5 * MINUTE)
        timePasses(MINUTE)
        timers.pause(1)
        timePasses(10 * MINUTE)
        timers.start(1)
        assertEquals(mapOf(1 to now.wallMs + 4 * MINUTE), clock.scheduled)
    }

    @Test
    fun aResetTimerStandsAtItsFullLength() = runTest {
        timers.add(5 * MINUTE)
        timePasses(MINUTE)
        timers.reset(1)
        timePasses(MINUTE)
        assertEquals(5 * MINUTE, timer(1).remaining(now))
        assertEquals(emptyMap<Int, Long>(), clock.scheduled)
    }

    @Test
    fun aDeletedTimerIsGoneAndHasNoBooking() = runTest {
        timers.add(5 * MINUTE)
        timers.delete(1)
        assertEquals(emptyList<Timer>(), timers.timers.first())
        assertEquals(emptyMap<Int, Long>(), clock.scheduled)
    }

    @Test
    fun aFinishedTimerRingsUntilItIsStopped() = runTest {
        timers.add(5 * MINUTE)
        timePasses(5 * MINUTE)
        timers.rang(1)
        assertEquals(listOf(1), ringingIds())
        timers.stopRinging()
        assertEquals(emptyList<Int>(), ringingIds())
        assertEquals(5 * MINUTE, timer(1).remaining(now))
    }

    @Test
    fun oneStopEndsEveryRingingTimerButNoRunningOne() = runTest {
        timers.add(5 * MINUTE)
        timers.add(5 * MINUTE)
        timers.add(9 * MINUTE)
        timePasses(5 * MINUTE)
        timers.rang(1)
        timers.rang(2)
        assertEquals(listOf(1, 2), ringingIds())
        timers.stopRinging()
        assertEquals(emptyList<Int>(), ringingIds())
        assertEquals(4 * MINUTE, timer(3).remaining(now))
    }

    @Test
    fun resettingOrDeletingARingingTimerSilencesIt() = runTest {
        timers.add(5 * MINUTE)
        timers.add(5 * MINUTE)
        timePasses(5 * MINUTE)
        timers.rang(1)
        timers.rang(2)
        timers.reset(1)
        assertEquals(listOf(2), ringingIds())
        timers.delete(2)
        assertEquals(emptyList<Int>(), ringingIds())
    }

    @Test
    fun aTimerThatIsNotRunningDoesNotRing() = runTest {
        timers.add(5 * MINUTE)
        timers.pause(1)
        timers.rang(1)
        timers.rang(99)
        assertEquals(emptyList<Int>(), ringingIds())
    }

    @Test
    fun aBookingThatComesTooEarlyIsMadeAgain() = runTest {
        timers.add(5 * MINUTE)
        now = now.copy(elapsedMs = now.elapsedMs + MINUTE, wallMs = now.wallMs + 60 * MINUTE)
        timers.rang(1)
        assertEquals(emptyList<Int>(), ringingIds())
        assertEquals(mapOf(1 to now.wallMs + 4 * MINUTE), clock.scheduled)
    }

    @Test
    fun aTimerNobodyStopsGoesQuietAndStaysFinished() = runTest {
        timers.add(5 * MINUTE)
        timePasses(5 * MINUTE)
        timers.rang(1)
        timers.beQuiet()
        assertEquals(emptyList<Int>(), ringingIds())
        assertEquals(0L, timer(1).remaining(now))
    }

    @Test
    fun aRebootBooksRunningTimersAgain() = runTest {
        timers.add(5 * MINUTE)
        timers.add(5 * MINUTE)
        timers.pause(2)
        clock.scheduled.clear()
        timePasses(MINUTE)
        now = now.copy(elapsedMs = 10_000, bootCount = 2)
        newProcess().restore()
        assertEquals(mapOf(1 to now.wallMs + 4 * MINUTE), clock.scheduled)
    }

    @Test
    fun aTimerThatFinishedWhileThePhoneWasOffDoesNotRingLater() = runTest {
        timers.add(5 * MINUTE)
        clock.scheduled.clear()
        timePasses(60 * MINUTE)
        newProcess().restore()
        assertEquals(emptyMap<Int, Long>(), clock.scheduled)
        assertEquals(0L, timer(1).remaining(now))
    }
}
