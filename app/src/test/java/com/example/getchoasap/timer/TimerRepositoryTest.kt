package com.example.getchoasap.timer

import com.example.getchoasap.data.TestAlarmClock
import com.example.getchoasap.data.TestTimerDao
import com.example.getchoasap.data.time.Moment
import com.example.getchoasap.data.time.Timer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val MINUTE = 60_000L

class TimerRepositoryTest {
    private val dao = TestTimerDao()
    private val clock = TestAlarmClock()
    private var now = Moment(elapsedMs = 500_000, wallMs = 1_000_000_000, bootCount = 1)
    private val alarmRings = MutableStateFlow(false)
    private val timers = newProcess()

    private fun newProcess() = TimerRepository(dao, clock, alarmRings) { now }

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

    private suspend fun TestScope.ringOneTimer() {
        timers.add(5 * MINUTE)
        timePasses(5 * MINUTE)
        timers.rang(1)
        backgroundScope.launch { timers.goQuietInTime() }
        runCurrent()
    }

    private suspend fun soundingIds() = timers.sounding.first().map { it.id }

    @Test
    fun aTimerNobodyStopsGoesQuietAndStaysFinished() = runTest {
        ringOneTimer()
        advanceTimeBy(5 * MINUTE - 1)
        assertEquals(listOf(1), soundingIds())
        advanceTimeBy(2)
        assertEquals(emptyList<Int>(), ringingIds())
        assertEquals(0L, timer(1).remaining(now))
    }

    @Test
    fun aTimerWaitsSilentlyForAnAlarmHoweverLongItRings() = runTest {
        alarmRings.value = true
        ringOneTimer()
        advanceTimeBy(30 * MINUTE)
        assertEquals(emptyList<Int>(), soundingIds())
        assertEquals(listOf(1), ringingIds())
        alarmRings.value = false
        runCurrent()
        assertEquals(listOf(1), soundingIds())
        advanceTimeBy(5 * MINUTE + 1)
        assertEquals(emptyList<Int>(), ringingIds())
    }

    @Test
    fun aTimerInterruptedByAnAlarmSoundsAgainAfterwards() = runTest {
        ringOneTimer()
        advanceTimeBy(MINUTE)
        alarmRings.value = true
        advanceTimeBy(10 * MINUTE)
        assertEquals(emptyList<Int>(), soundingIds())
        alarmRings.value = false
        runCurrent()
        assertEquals(listOf(1), soundingIds())
    }

    @Test
    fun aTimerThatJoinsLateStillGetsItsFullTime() = runTest {
        timers.add(9 * MINUTE)
        timers.add(5 * MINUTE)
        timePasses(5 * MINUTE)
        timers.rang(2)
        backgroundScope.launch { timers.goQuietInTime() }
        advanceTimeBy(4 * MINUTE)
        timePasses(4 * MINUTE)
        timers.rang(1)
        advanceTimeBy(4 * MINUTE)
        assertEquals(listOf(2, 1), soundingIds())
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
    @Test
    fun restoringJustAfterATimerEndedKeepsItsBooking() = runTest {
        timers.add(5 * MINUTE)
        val booked = clock.scheduled.toMap()
        timePasses(5 * MINUTE)
        timers.restore()
        assertEquals(booked, clock.scheduled)
        timers.pause(1)
        assertEquals(booked, clock.scheduled)
    }

    @Test
    fun aShortTimerRingsOnTimeWhileTheAppIsOpen() = runTest {
        var started = 0
        backgroundScope.launch { timers.ringWhileOpen { started++ } }
        timers.add(2_000)
        runCurrent()
        timePasses(2_000)
        advanceTimeBy(2_001)
        assertEquals(listOf(1), ringingIds())
        assertEquals(1, started)
    }

    @Test
    fun aTimerThatWentQuietDoesNotRingAgainWhenTheAppOpens() = runTest {
        timers.add(5 * MINUTE)
        timePasses(6 * MINUTE)
        backgroundScope.launch { timers.ringWhileOpen {} }
        advanceTimeBy(MINUTE)
        assertEquals(emptyList<Int>(), ringingIds())
    }

    @Test
    fun aTimerPausedWhileTheAppIsOpenDoesNotRing() = runTest {
        backgroundScope.launch { timers.ringWhileOpen {} }
        timers.add(5_000)
        runCurrent()
        timePasses(1_000)
        timers.pause(1)
        timePasses(60_000)
        advanceTimeBy(60_000)
        assertEquals(emptyList<Int>(), ringingIds())
    }
}
