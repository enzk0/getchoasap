package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.Ending
import com.example.getchoasap.data.HistoryEntry
import com.example.getchoasap.motion.MotionState
import com.example.getchoasap.motion.UnavailableReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

class WakeUpTest {
    private val seven = Alarm(id = 1, hour = 7)
    private var now = ZonedDateTime.parse("2026-12-24T07:00+01:00[Europe/Berlin]")
    private val history = mutableListOf<HistoryEntry>()
    private val wakeUp = WakeUp(now = { now }, onEnded = { entry -> history.add(entry) })

    @Test
    fun itKnowsWhichAlarmRang() {
        assertNull(wakeUp.ring.value?.alarm)
        wakeUp.start(seven)
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aSecondAlarmJoinsTheFirst() {
        wakeUp.start(seven)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun stopEndsIt() {
        wakeUp.start(seven)
        wakeUp.stop(wakeUp.ring.value!!)
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun aFinishedChallengeEndsIt() {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(1f))
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun anUnfinishedChallengeKeepsItGoing() {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(0.99f))
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aNewOneCanStartAfterTheLastEnded() {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        wakeUp.stop(wakeUp.ring.value!!)
        wakeUp.start(eight)
        assertEquals(eight, wakeUp.ring.value?.alarm)
    }

    @Test
    fun anOldRingCannotEndTheNextOne() {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        val oldRing = wakeUp.ring.value!!
        wakeUp.stop(wakeUp.ring.value!!)
        wakeUp.start(eight)
        wakeUp.report(oldRing, MotionState.Measuring(1f))
        assertEquals(eight, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aJoiningAlarmDoesNotResetTheWait() {
        wakeUp.start(seven)
        wakeUp.ring.value!!.startChallenge(100_000)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        assertEquals(10_000L, wakeUp.ring.value!!.untilStop(120_000))
    }

    @Test
    fun theNextRingStartsWithAFreshWait() {
        wakeUp.start(seven)
        wakeUp.ring.value!!.startChallenge(100_000)
        wakeUp.stop(wakeUp.ring.value!!)
        wakeUp.start(seven)
        assertEquals(30_000L, wakeUp.ring.value!!.untilStop(200_000))
    }

    @Test
    fun aFinishedChallengeIsSavedAsPassed() {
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
    fun stopIsSavedAsWaited() {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(0.5f))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.WAITED), history.map { it.ending })
    }

    @Test
    fun stopWithoutAWorkingChallengeIsSavedAsUnavailable() {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Unavailable(UnavailableReason.NO_PERMISSION))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.UNAVAILABLE), history.map { it.ending })
    }

    @Test
    fun aClockSetBackDoesNotGiveNegativeMinutes() {
        wakeUp.start(seven)
        now = now.minusHours(1)
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(0, history.single().minutesToEnd)
    }

    @Test
    fun aTimeZoneChangeDoesNotChangeTheMinutes() {
        wakeUp.start(seven)
        now = now.plusMinutes(3).withZoneSameInstant(ZoneId.of("Asia/Manila"))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(3, history.single().minutesToEnd)
    }

    @Test
    fun aChallengeThatWorksAgainCountsAsWaited() {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, MotionState.Unavailable(UnavailableReason.DETECTION_FAILING))
        wakeUp.report(wakeUp.ring.value!!, MotionState.Measuring(0f))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.WAITED), history.map { it.ending })
    }

    @Test
    fun oneRingIsSavedOnce() {
        wakeUp.start(seven)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        val ring = wakeUp.ring.value!!
        wakeUp.report(ring, MotionState.Measuring(1f))
        wakeUp.report(ring, MotionState.Measuring(1f))
        wakeUp.stop(ring)
        assertEquals(1, history.size)
    }

    @Test
    fun aCancelledRingIsNotSaved() {
        wakeUp.start(seven)
        wakeUp.cancel()
        assertNull(wakeUp.ring.value)
        assertEquals(emptyList<HistoryEntry>(), history)
    }
}
