package com.example.getchoasap.alarms

import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmDialogTest {
    @Test
    fun scrollingForwardPastTwelveSwitchesPeriod() {
        assertEquals(12, flipPeriodAtTwelve(11, 0))
        assertEquals(0, flipPeriodAtTwelve(23, 12))
    }

    @Test
    fun scrollingBackPastTwelveSwitchesPeriod() {
        assertEquals(23, flipPeriodAtTwelve(0, 11))
        assertEquals(11, flipPeriodAtTwelve(12, 23))
    }

    @Test
    fun otherChangesKeepThePickedHour() {
        assertEquals(11, flipPeriodAtTwelve(10, 11))
        assertEquals(15, flipPeriodAtTwelve(3, 15))
        assertEquals(12, flipPeriodAtTwelve(12, 12))
    }
}
