package com.example.getchoasap.alarms

import com.example.getchoasap.data.wakeup.Streak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StreakTextTest {
    @Test
    fun nothingToShowWithoutAStreakOrCharges() {
        assertNull(streakTextOf(Streak(days = 0, charges = 0)))
    }

    @Test
    fun oneIsSingular() {
        assertEquals("Streak: 1 day", streakTextOf(Streak(days = 1, charges = 0)))
        assertEquals("Streak: 3 days, 1 extra snooze", streakTextOf(Streak(days = 3, charges = 1)))
    }

    @Test
    fun chargesStayVisibleAfterALostStreak() {
        assertEquals("Streak: 0 days, 2 extra snoozes", streakTextOf(Streak(days = 0, charges = 2)))
    }
}
