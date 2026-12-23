package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetchoTest {
    private val seven = Alarm(id = 1, hour = 7)
    private val getcho = Getcho()

    @Test
    fun itKnowsWhichAlarmRang() {
        assertNull(getcho.alarm.value)
        getcho.start(seven)
        assertEquals(seven, getcho.alarm.value)
    }

    @Test
    fun aSecondAlarmJoinsTheFirst() {
        getcho.start(seven)
        getcho.start(Alarm(id = 2, hour = 7, minute = 1))
        assertEquals(seven, getcho.alarm.value)
    }

    @Test
    fun stopEndsIt() {
        getcho.start(seven)
        getcho.stop()
        assertNull(getcho.alarm.value)
    }

    @Test
    fun aFinishedChallengeEndsIt() {
        getcho.start(seven)
        getcho.progress(1f)
        assertNull(getcho.alarm.value)
    }

    @Test
    fun anUnfinishedChallengeKeepsItGoing() {
        getcho.start(seven)
        getcho.progress(0.99f)
        assertEquals(seven, getcho.alarm.value)
    }

    @Test
    fun aNewOneCanStartAfterTheLastEnded() {
        val eight = Alarm(id = 2, hour = 8)
        getcho.start(seven)
        getcho.stop()
        getcho.start(eight)
        assertEquals(eight, getcho.alarm.value)
    }
}
