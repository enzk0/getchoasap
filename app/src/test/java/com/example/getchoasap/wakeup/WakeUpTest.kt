package com.example.getchoasap.wakeup

import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.challenge.UnavailableReason
import com.example.getchoasap.data.TestWakeUpDao
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.data.alarm.ChallengeChoice
import com.example.getchoasap.data.alarm.ChallengeType
import com.example.getchoasap.data.wakeup.Ending
import com.example.getchoasap.data.wakeup.HistoryEntry
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WakeUpTest {
    private val seven = Alarm(id = 1, hour = 7)
    private var now = ZonedDateTime.parse("2026-12-24T07:00+01:00[Europe/Berlin]")
    private val dao = TestWakeUpDao()
    private val history get() = dao.history
    private val nextRing = TestNextRingClock()
    private val notices = TestNotices()
    private val missed get() = notices.missed
    private var elapsed = 100_000L
    private val wakeUp = newProcess()

    private fun newProcess() = WakeUp(
        dao = dao,
        nextRing = nextRing,
        notices = notices,
        now = { now },
        elapsedMs = { elapsed },
        random = Random(1)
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
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Measuring(1f))
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun anUnfinishedChallengeKeepsItGoing() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Measuring(0.99f))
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
        wakeUp.report(oldRing, oldRing.challenge.value, ChallengeState.Measuring(1f))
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
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Measuring(1f))
        val expected = HistoryEntry(
            firstRing = LocalDateTime.of(2026, 12, 24, 7, 0),
            ending = Ending.PASSED,
            minutesToEnd = 4,
            label = "Gym",
            challenge = ChallengeType.MOTION
        )
        assertEquals(listOf(expected), history)
    }

    @Test
    fun stopIsSavedAsWaited() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Measuring(0.5f))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.WAITED), history.map { it.ending })
    }

    @Test
    fun stopWithoutAWorkingChallengeIsSavedAsUnavailable() = runTest {
        wakeUp.start(seven)
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Unavailable(UnavailableReason.NO_PERMISSION))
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
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Unavailable(UnavailableReason.DETECTION_FAILING))
        wakeUp.report(wakeUp.ring.value!!, ChallengeType.MOTION, ChallengeState.Measuring(0f))
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(listOf(Ending.WAITED), history.map { it.ending })
    }

    @Test
    fun oneRingIsSavedOnce() = runTest {
        wakeUp.start(seven)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        val ring = wakeUp.ring.value!!
        wakeUp.report(ring, ring.challenge.value, ChallengeState.Measuring(1f))
        wakeUp.report(ring, ring.challenge.value, ChallengeState.Measuring(1f))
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

    private fun minutesFromStart(minutes: Long): Long =
        ZonedDateTime.parse("2026-12-24T07:00+01:00[Europe/Berlin]").plusMinutes(minutes).toInstant().toEpochMilli()

    private fun pass(minutes: Long) {
        now = now.plusMinutes(minutes)
        elapsed += minutes * 60_000
    }

    @Test
    fun aRingBooksTheNextOneTenMinutesLater() = runTest {
        wakeUp.start(seven)
        assertEquals(minutesFromStart(10), nextRing.bookedAt)
        assertEquals(minutesFromStart(10), dao.saved?.nextRingAt)
    }

    @Test
    fun endingItRemovesTheBookingAndTheSavedWakeUp() = runTest {
        wakeUp.start(seven)
        wakeUp.stop(wakeUp.ring.value!!)
        assertNull(nextRing.bookedAt)
        assertNull(dao.saved)
    }

    @Test
    fun theBookedRingStartsAFreshRingAndUsesASnooze() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        wakeUp.interrupt()
        pass(10)
        wakeUp.ringAgain()
        val ring = wakeUp.ring.value!!
        assertEquals(seven.id, ring.alarm.id)
        assertEquals(1, ring.snoozesUsed)
        assertEquals(false, ring.challengeStarted.value)
        assertEquals(minutesFromStart(20), nextRing.bookedAt)
    }

    @Test
    fun theThirdRingIsTheLast() = runTest {
        wakeUp.start(seven)
        repeat(2) {
            pass(10)
            wakeUp.ringAgain()
        }
        assertEquals(2, wakeUp.ring.value!!.snoozesUsed)
        assertNull(nextRing.bookedAt)
    }

    @Test
    fun theBookedRingAlsoWorksAfterTheAppWasKilled() = runTest {
        wakeUp.start(seven)
        pass(10)
        val restarted = newProcess()
        restarted.ringAgain()
        pass(1)
        restarted.stop(restarted.ring.value!!)
        val entry = history.single()
        assertEquals(LocalDateTime.of(2026, 12, 24, 7, 0), entry.firstRing)
        assertEquals(11, entry.minutesToEnd)
        assertEquals(1, entry.snoozesUsed)
    }

    @Test
    fun aRingThatIsNoLongerBookedDoesNothing() = runTest {
        wakeUp.ringAgain()
        assertNull(wakeUp.ring.value)
        wakeUp.start(seven)
        pass(3)
        wakeUp.ringAgain()
        assertEquals(0, wakeUp.ring.value!!.snoozesUsed)
    }

    @Test
    fun givingUpKeepsTheWakeUpForTheNextRing() = runTest {
        wakeUp.start(seven)
        pass(5)
        wakeUp.giveUp(wakeUp.ring.value!!)
        assertNull(wakeUp.ring.value)
        assertEquals(minutesFromStart(10), nextRing.bookedAt)
        assertEquals(emptyList<HistoryEntry>(), history)
        assertEquals(emptyList<Alarm>(), missed)
    }

    @Test
    fun givingUpTheLastRingIsAMissedAlarm() = runTest {
        wakeUp.start(seven)
        repeat(2) {
            pass(5)
            wakeUp.giveUp(wakeUp.ring.value!!)
            pass(5)
            wakeUp.ringAgain()
        }
        pass(5)
        wakeUp.giveUp(wakeUp.ring.value!!)
        assertNull(wakeUp.ring.value)
        assertNull(dao.saved)
        assertEquals(listOf(seven), missed)
        val entry = history.single()
        assertEquals(Ending.MISSED, entry.ending)
        assertEquals(25, entry.minutesToEnd)
        assertEquals(2, entry.snoozesUsed)
    }

    @Test
    fun startingTheChallengeMovesTheNextRingOnce() = runTest {
        wakeUp.start(seven)
        pass(4)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        pass(2)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        assertEquals(minutesFromStart(14), nextRing.bookedAt)
    }

    @Test
    fun anAlarmDuringTheSilenceJoinsAndRingsNow() = runTest {
        wakeUp.start(seven)
        pass(5)
        wakeUp.giveUp(wakeUp.ring.value!!)
        pass(2)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 7))
        assertEquals(seven, wakeUp.ring.value!!.alarm)
        assertEquals(1, wakeUp.ring.value!!.snoozesUsed)
    }

    @Test
    fun restoreBooksTheNextRingAgain() = runTest {
        wakeUp.start(seven)
        nextRing.cancel()
        newProcess().restore()
        assertEquals(minutesFromStart(10), nextRing.bookedAt)
    }

    @Test
    fun aWakeUpKilledInItsLastRingIsMissedOnRestore() = runTest {
        wakeUp.start(seven)
        repeat(2) {
            pass(10)
            wakeUp.ringAgain()
        }
        newProcess().restore()
        assertEquals(listOf(seven), missed)
        assertEquals(25, history.single().minutesToEnd)
    }

    @Test
    fun restoreLeavesARunningLastRingAlone() = runTest {
        wakeUp.start(seven)
        repeat(2) {
            pass(10)
            wakeUp.ringAgain()
        }
        wakeUp.restore()
        assertEquals(emptyList<Alarm>(), missed)
        assertEquals(2, wakeUp.ring.value!!.snoozesUsed)
    }

    @Test
    fun aNextRingLongOverdueIsMissedOnRestore() = runTest {
        wakeUp.start(seven)
        nextRing.cancel()
        pass(16)
        newProcess().restore()
        assertEquals(listOf(seven), missed)
        assertNull(nextRing.bookedAt)
    }

    @Test
    fun anAlarmAfterAForgottenWakeUpStartsAFreshOne() = runTest {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        pass(60)
        val restarted = newProcess()
        restarted.start(eight)
        assertEquals(listOf(seven), missed)
        assertEquals(eight, restarted.ring.value!!.alarm)
        assertEquals(0, restarted.ring.value!!.snoozesUsed)
    }

    @Test
    fun snoozeIsQuietForFiveMinutes() = runTest {
        wakeUp.start(seven)
        pass(1)
        wakeUp.snooze(wakeUp.ring.value!!)
        assertNull(wakeUp.ring.value)
        assertEquals(minutesFromStart(6), nextRing.bookedAt)
        assertEquals(minutesFromStart(6), notices.quietUntil)
        assertEquals(emptyList<HistoryEntry>(), history)
    }

    @Test
    fun anAlarmHasTwoSnoozes() = runTest {
        wakeUp.start(seven)
        assertEquals(2, wakeUp.ring.value!!.snoozesLeft)
        repeat(2) {
            wakeUp.snooze(wakeUp.ring.value!!)
            pass(5)
            wakeUp.ringAgain()
        }
        assertEquals(0, wakeUp.ring.value!!.snoozesLeft)
        wakeUp.snooze(wakeUp.ring.value!!)
        assertEquals(2, wakeUp.ring.value!!.snoozesUsed)
    }

    @Test
    fun ringNowEndsTheQuietEarly() = runTest {
        wakeUp.start(seven)
        wakeUp.snooze(wakeUp.ring.value!!)
        pass(2)
        wakeUp.ringNow()
        assertEquals(1, wakeUp.ring.value!!.snoozesUsed)
        assertNull(notices.quietUntil)
    }

    @Test
    fun ringNowDoesNothingWithoutAWakeUp() = runTest {
        wakeUp.ringNow()
        assertNull(wakeUp.ring.value)
        wakeUp.start(seven)
        wakeUp.ringNow()
        assertEquals(0, wakeUp.ring.value!!.snoozesUsed)
    }

    @Test
    fun theQuietAfterGivingUpIsAnnouncedToo() = runTest {
        wakeUp.start(seven)
        pass(5)
        wakeUp.giveUp(wakeUp.ring.value!!)
        assertEquals(minutesFromStart(10), notices.quietUntil)
        notices.clear()
        newProcess().restore()
        assertEquals(minutesFromStart(10), notices.quietUntil)
    }

    @Test
    fun aMissedWakeUpIsNoLongerAnnounced() = runTest {
        wakeUp.start(seven)
        wakeUp.snooze(wakeUp.ring.value!!)
        pass(60)
        newProcess().restore()
        assertNull(notices.quietUntil)
        assertEquals(listOf(seven), missed)
    }

    private fun earnOneCharge() {
        for (day in 1..3) {
            history.add(
                HistoryEntry(
                    id = day,
                    firstRing = LocalDateTime.of(2026, 12, day, 7, 0),
                    ending = Ending.PASSED,
                    minutesToEnd = 1
                )
            )
        }
    }

    private suspend fun snoozeAndRing() {
        wakeUp.snooze(wakeUp.ring.value!!)
        pass(5)
        wakeUp.ringAgain()
    }

    @Test
    fun aChargeIsUsedAfterTheTwoSnoozes() = runTest {
        earnOneCharge()
        wakeUp.start(seven)
        assertEquals(3, wakeUp.ring.value!!.snoozesLeft)
        repeat(3) { snoozeAndRing() }
        assertEquals(0, wakeUp.ring.value!!.snoozesLeft)
        wakeUp.stop(wakeUp.ring.value!!)
        assertEquals(3, history.last().snoozesUsed)
        assertEquals(1, history.last().chargesUsed)
        assertEquals(0, wakeUp.streak.first().charges)
    }

    @Test
    fun givingUpNeverUsesACharge() = runTest {
        earnOneCharge()
        wakeUp.start(seven)
        repeat(2) { snoozeAndRing() }
        assertNull(nextRing.bookedAt)
        pass(5)
        wakeUp.giveUp(wakeUp.ring.value!!)
        assertEquals(listOf(seven), missed)
        assertEquals(0, history.last().chargesUsed)
    }

    @Test
    fun theAlarmDecidesTheChallenge() = runTest {
        wakeUp.start(seven.copy(challenge = ChallengeChoice.MATH))
        val ring = wakeUp.ring.value!!
        assertEquals(ChallengeType.MATH, ring.challenge.value)
        wakeUp.report(ring, ring.challenge.value, ChallengeState.Measuring(1f))
        assertEquals(ChallengeType.MATH, history.single().challenge)
    }

    @Test
    fun randomPicksEveryChallengeNowAndThen() = runTest {
        val picked = (1..30).map {
            wakeUp.start(seven.copy(challenge = ChallengeChoice.RANDOM))
            val ring = wakeUp.ring.value!!
            wakeUp.stop(ring)
            ring.challenge.value
        }
        assertEquals(setOf(ChallengeType.MOTION, ChallengeType.MATH), picked.toSet())
    }

    @Test
    fun aMissedAlarmHasNoChallenge() = runTest {
        wakeUp.start(seven)
        pass(60)
        newProcess().restore()
        assertNull(history.single().challenge)
    }

    @Test
    fun aClockSetBackDuringARingKeepsTheQuietShort() = runTest {
        wakeUp.start(seven)
        pass(5)
        now = now.minusHours(1)
        wakeUp.giveUp(wakeUp.ring.value!!)
        assertEquals(minutesFromStart(-50), nextRing.bookedAt)
    }

    @Test
    fun aClockSetBackDuringTheQuietBringsTheNextRingForward() = runTest {
        wakeUp.start(seven)
        wakeUp.snooze(wakeUp.ring.value!!)
        now = now.minusHours(1)
        wakeUp.restore()
        assertEquals(minutesFromStart(-50), nextRing.bookedAt)
    }

    @Test
    fun aLateReportFromTheOtherChallengeIsIgnored() = runTest {
        wakeUp.start(seven)
        val ring = wakeUp.ring.value!!
        wakeUp.switchChallenge(ring)
        wakeUp.report(ring, ChallengeType.MOTION, ChallengeState.Measuring(1f))
        assertEquals(ring, wakeUp.ring.value)
        wakeUp.report(ring, ChallengeType.MOTION, ChallengeState.Unavailable(UnavailableReason.DETECTION_FAILING))
        wakeUp.stop(ring)
        assertEquals(Ending.WAITED, history.single().ending)
    }
    private suspend fun crashAndRingAgain(): Ring {
        pass(10)
        val restarted = newProcess()
        restarted.ringAgain()
        return restarted.ring.value!!
    }

    @Test
    fun aChallengeThatNeverEndedIsFollowedByMath() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        assertEquals(ChallengeType.MATH, crashAndRingAgain().challenge.value)
    }

    @Test
    fun switchingKeepsTheTimeLeftAndIsSavedToo() = runTest {
        wakeUp.start(seven.copy(challenge = ChallengeChoice.MATH))
        wakeUp.startChallenge(wakeUp.ring.value!!)
        pass(2)
        wakeUp.switchChallenge(wakeUp.ring.value!!)
        assertEquals(ChallengeType.MOTION, dao.saved?.startedChallenge)
        assertEquals(minutesFromStart(10), nextRing.bookedAt)
    }

    @Test
    fun aRingKilledBeforeItsChallengeStartedKeepsTheChallenge() = runTest {
        wakeUp.start(seven)
        assertEquals(ChallengeType.MOTION, crashAndRingAgain().challenge.value)
    }

    @Test
    fun aSnoozedChallengeStaysTheSame() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        wakeUp.snooze(wakeUp.ring.value!!)
        assertEquals(ChallengeType.MOTION, crashAndRingAgain().challenge.value)
    }

    @Test
    fun openingTheAppAfterACrashStillLeadsToMath() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        newProcess().restore()
        assertEquals(ChallengeType.MATH, crashAndRingAgain().challenge.value)
    }

    @Test
    fun mathStaysForTheRestOfTheWakeUpAfterACrash() = runTest {
        wakeUp.start(seven)
        wakeUp.startChallenge(wakeUp.ring.value!!)
        pass(10)
        val restarted = newProcess()
        restarted.ringAgain()
        restarted.snooze(restarted.ring.value!!)
        assertEquals(ChallengeType.MATH, crashAndRingAgain().challenge.value)
    }

    @Test
    fun aClockSetForwardDuringARingDoesNotStartTheNextOneEarly() = runTest {
        wakeUp.start(seven)
        now = now.plusHours(3)
        wakeUp.ringAgain()
        assertEquals(0, wakeUp.ring.value!!.snoozesUsed)
        assertEquals(minutesFromStart(190), nextRing.bookedAt)
    }

    @Test
    fun aClockSetBackDuringARingMovesTheNextOne() = runTest {
        wakeUp.start(seven)
        now = now.minusHours(1)
        wakeUp.restore()
        assertEquals(minutesFromStart(-50), nextRing.bookedAt)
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

class TestNotices : WakeUpNotices {
    val missed = mutableListOf<Alarm>()
    var quietUntil: Long? = null

    override fun quietUntil(nextRingAt: Long) {
        quietUntil = nextRingAt
    }

    override fun clear() {
        quietUntil = null
    }

    override fun missed(alarm: Alarm) {
        missed.add(alarm)
    }
}
