package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WakeUpTest {
    private val seven = Alarm(id = 1, hour = 7)
    private val wakeUp = WakeUp()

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
        wakeUp.stop()
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun aFinishedChallengeEndsIt() {
        wakeUp.start(seven)
        wakeUp.progress(wakeUp.ring.value!!, 1f)
        assertNull(wakeUp.ring.value?.alarm)
    }

    @Test
    fun anUnfinishedChallengeKeepsItGoing() {
        wakeUp.start(seven)
        wakeUp.progress(wakeUp.ring.value!!, 0.99f)
        assertEquals(seven, wakeUp.ring.value?.alarm)
    }

    @Test
    fun aNewOneCanStartAfterTheLastEnded() {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        wakeUp.stop()
        wakeUp.start(eight)
        assertEquals(eight, wakeUp.ring.value?.alarm)
    }

    @Test
    fun anOldRingCannotEndTheNextOne() {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        val oldRing = wakeUp.ring.value!!
        wakeUp.stop()
        wakeUp.start(eight)
        wakeUp.progress(oldRing, 1f)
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
        wakeUp.stop()
        wakeUp.start(seven)
        assertEquals(30_000L, wakeUp.ring.value!!.untilStop(200_000))
    }
}
