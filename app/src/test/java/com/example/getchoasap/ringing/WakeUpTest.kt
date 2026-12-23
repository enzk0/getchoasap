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
        assertNull(wakeUp.alarm.value)
        wakeUp.start(seven)
        assertEquals(seven, wakeUp.alarm.value)
    }

    @Test
    fun aSecondAlarmJoinsTheFirst() {
        wakeUp.start(seven)
        wakeUp.start(Alarm(id = 2, hour = 7, minute = 1))
        assertEquals(seven, wakeUp.alarm.value)
    }

    @Test
    fun stopEndsIt() {
        wakeUp.start(seven)
        wakeUp.stop()
        assertNull(wakeUp.alarm.value)
    }

    @Test
    fun aFinishedChallengeEndsIt() {
        wakeUp.start(seven)
        wakeUp.progress(1f)
        assertNull(wakeUp.alarm.value)
    }

    @Test
    fun anUnfinishedChallengeKeepsItGoing() {
        wakeUp.start(seven)
        wakeUp.progress(0.99f)
        assertEquals(seven, wakeUp.alarm.value)
    }

    @Test
    fun aNewOneCanStartAfterTheLastEnded() {
        val eight = Alarm(id = 2, hour = 8)
        wakeUp.start(seven)
        wakeUp.stop()
        wakeUp.start(eight)
        assertEquals(eight, wakeUp.alarm.value)
    }
}
