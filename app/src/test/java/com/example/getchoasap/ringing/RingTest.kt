package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.ChallengeType
import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.challenge.UnavailableReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

class RingTest {
    private val ring = Ring(
        alarm = Alarm(id = 1, hour = 7),
        firstRing = ZonedDateTime.parse("2026-12-24T07:00Z"),
        snoozesUsed = 0,
        snoozesLeft = 2,
        firstChallenge = ChallengeType.MOTION,
        startedMs = 100_000
    )

    @Test
    fun lookingAtTheScreenDoesNotStartTheWait() {
        ring.screenShown(100_000)
        assertFalse(ring.challengeStarted.value)
        assertEquals(30_000L, ring.untilStop(200_000))
    }

    @Test
    fun startingTheChallengeStartsTheWait() {
        ring.screenShown(100_000)
        ring.startChallenge(200_000)
        assertTrue(ring.challengeStarted.value)
        assertEquals(20_000L, ring.untilStop(210_000))
    }

    @Test
    fun theWaitOnlyCountsWhileTheScreenIsVisible() {
        ring.screenShown(100_000)
        ring.startChallenge(200_000)
        ring.screenHidden(210_000)
        assertEquals(20_000L, ring.untilStop(270_000))
        ring.screenShown(270_000)
        assertEquals(15_000L, ring.untilStop(275_000))
    }

    @Test
    fun itGivesUpAfterFiveMinutes() {
        assertEquals(60_000L, ring.untilGiveUp(340_000))
        assertEquals(0L, ring.untilGiveUp(400_000))
        assertEquals(0L, ring.untilGiveUp(500_000))
    }

    @Test
    fun startingTheChallengeGivesFiveFreshMinutesOnce() {
        ring.startChallenge(300_000)
        ring.startChallenge(500_000)
        assertEquals(100_000L, ring.untilGiveUp(500_000))
    }

    @Test
    fun switchingGoesToTheOtherChallengeAndKeepsTheWait() {
        ring.startChallenge(100_000)
        ring.report(ChallengeState.Unavailable(UnavailableReason.CAMERA_FAILED))
        ring.switchChallenge()
        assertEquals(ChallengeType.MATH, ring.challenge.value)
        assertFalse(ring.challengeUnavailable)
        assertEquals(20_000L, ring.untilStop(110_000))
        ring.switchChallenge()
        assertEquals(ChallengeType.MOTION, ring.challenge.value)
    }

    @Test
    fun switchingRestartsTheMath() {
        ring.math.answer(ring.math.progress.value.question.answer)
        ring.switchChallenge()
        assertEquals(0, ring.math.progress.value.correct)
    }
}
