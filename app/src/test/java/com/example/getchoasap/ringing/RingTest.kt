package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

class RingTest {
    private val ring = Ring(Alarm(id = 1, hour = 7), ZonedDateTime.parse("2026-12-24T07:00Z"))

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
}
