package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.Ending
import com.example.getchoasap.data.HistoryEntry
import com.example.getchoasap.data.TestWakeUpDao
import com.example.getchoasap.motion.MotionState
import com.example.getchoasap.motion.UnavailableReason
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

class WakeUpTest {
    private val seven = Alarm(id = 1, hour = 7)
    private var now = ZonedDateTime.parse("2026-12-24T07:00+01:00[Europe/Berlin]")
    private val dao = TestWakeUpDao()
    private val history get() = dao.history
    private val nextRing = TestNextRingClock()
    private val missed = mutableListOf<Alarm>()
    private var elapsed = 100_000L
    private val wakeUp = newProcess()

    private fun newProcess() = WakeUp(
        dao = dao,
        nextRing = nextRing,
        onMissed = { alarm -> missed.add(alarm) },
        now = { now },
        elapsedMs = { elapsed }
    )

    @Test
    fun itKnowsWhichAlarmRang() = runTest {
        assertNull(wakeUp.ring.value?.alarm)
        wakeUp.start(seven)
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aSecondAlarmJoinsTheFirst() = runTest {
        wakeUp.start(seven)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun stopEndsIt() = runTest {
        wakeUp.start(seven)
        wakeUp.stop(wakeUp.ring.value!!)
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun aFinishedChallengeEndsIt() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(1f))
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun anUnfinishedChallengeKeepsItGoing() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(0.99f))
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aNewOneCanStartAfterTheLastEnded() = runTest {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        wakeUp.stop(wakeUp.ring.value!!)
        wakeUp.start(eight)
        assertEquals(eight, wakeUp.ring.value?.alarm)
    }

    @Test
    fun anOldRingCannotEndTheNextOne() = runTest {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        val oldRing = wakeUp.ring.value!!
        wakeUp.stop(wakeUp.ring.value!!)
        wakeUp.start(eight)
        wakeUp.report(oldRing, MotionState.Measuring(1f))
        assertEquals(eight, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aJoiningAlarmDoesNotResetTheWait() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        assertEquals(10_000L, wakeUp.ring.value!!.untilStop(120_000))
    }

    @Test
    fun theNextRingStartsWithAFreshWait() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        wakeUp.stop(wakeUp.ring.value!!)
        wakeUp.start(seven)
        assertEquals(30_000L, wakeUp.ring.value!!.untilStop(200_000))
    }

    @Test
    fun aFinishedChallengeIsSavedAsPassed() = runTest {
        wakeUp.start(seven.copy(label = "Gym"))
        now = now.plusMinutes(4).plusSeconds(50)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(1f))
        val expected = HistoryEntry(
            firstRing = LocalDateTime.of(2026, 12, 24, 7, 0),
            ending = Ending.PASSED,
            minutesToEnd = 4,
            label = "Gym"
        )
        assertEquals(listOf(expected), history)
    }

    @Test
    fun stopIsSavedAsWaited() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(0.5f))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.WAITED), history.map { it.ending })
    }

    @Test
    fun stopWithoutAWorkingChallengeIsSavedAsUnavailable() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Unavailable(UnavailableReason.NO_PERMISSION))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.UNAVAILABLE), history.map { it.ending })
    }

    @Test
    fun aClockSetBackDoesNotGiveNegativeMinutes() = runTest {
        wakeUp.start(seven)
        now = now.minusHours(1)
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(0, history.single().minutesToEnd)
    }

    @Test
    fun aTimeZoneChangeDoesNotChangeTheMinutes() = runTest {
        wakeUp.start(seven)
        now = now.plusMinutes(3).withZoneSameInstant(ZoneId.of("Asia/Manila"))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(3, history.single().minutesToEnd)
    }

    @Test
    fun aChallengeThatWorksAgainCountsAsWaited() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Unavailable(UnavailableReason.DETECTION_FAILING))
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(0f))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.WAITED), history.map { it.ending })
    }

    @Test
    fun oneRingIsSavedOnce() = runTest {
        wakeUp.start(seven)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        val ring = wakeUp.ring.value!!
        wakeUp.report(ring, MotionState.Measuring(1f))
        wakeUp.report(ring, MotionState.Measuring(1f))
        wakeUp.stop(ring)
        assertEquals(1, history.size)
    }

    @Test
    fun anInterruptedRingIsNotSaved() = runTest {
        wakeUp.start(seven)
        wakeUp.interrupt()
        assertNull(wakeUp.ring.value)
        assertEquals(emptyList<HistoryEntry>(), history)
    }
}

class TestNextRingClock : NextRingClock {
    var bookedAt: Long? = null

    override fun set(triggerAtMillis: Long) {
        bookedAt = triggerAtMillis
    }

    override fun cancel() {
        bookedAt = null
    }
}
