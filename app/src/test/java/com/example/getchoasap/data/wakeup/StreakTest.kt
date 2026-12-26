package com.example.getchoasap.data.wakeup

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class StreakTest {
    private val history = mutableListOf<HistoryEntry>()

    private fun ended(day: Int, ending: Ending, hour: Int = 7, chargesUsed: Int = 0) {
        history.add(
            HistoryEntry(
                id = history.size + 1,
                firstRing = LocalDateTime.of(2026, 12, day, hour, 0),
                ending = ending,
                minutesToEnd = 1,
                chargesUsed = chargesUsed
            )
        )
    }

    @Test
    fun withoutHistoryThereIsNothing() {
        assertEquals(Streak(days = 0, charges = 0), streakOf(history))
    }

    @Test
    fun everyPassedDayCounts() {
        ended(1, Ending.PASSED)
        ended(2, Ending.PASSED)
        assertEquals(2, streakOf(history).days)
    }

    @Test
    fun aDayWithoutAnAlarmChangesNothing() {
        ended(1, Ending.PASSED)
        ended(9, Ending.PASSED)
        assertEquals(2, streakOf(history).days)
    }

    @Test
    fun everyOtherEndingSetsItBack() {
        for (ending in listOf(Ending.WAITED, Ending.UNAVAILABLE, Ending.MISSED)) {
            history.clear()
            ended(1, Ending.PASSED)
            ended(2, ending)
            assertEquals(0, streakOf(history).days)
        }
    }

    @Test
    fun theFirstFinishedAlarmDecidesTheDay() {
        ended(1, Ending.PASSED, hour = 7)
        ended(1, Ending.WAITED, hour = 14)
        ended(2, Ending.PASSED, hour = 7)
        ended(2, Ending.PASSED, hour = 8)
        assertEquals(2, streakOf(history).days)
    }

    @Test
    fun everyThirdDayInARowGivesACharge() {
        for (day in 1..7) ended(day, Ending.PASSED)
        assertEquals(Streak(days = 7, charges = 2), streakOf(history))
    }

    @Test
    fun chargesSurviveALostStreak() {
        for (day in 1..3) ended(day, Ending.PASSED)
        ended(4, Ending.WAITED)
        ended(5, Ending.PASSED)
        assertEquals(Streak(days = 1, charges = 1), streakOf(history))
    }

    @Test
    fun usedChargesAreGone() {
        for (day in 1..6) ended(day, Ending.PASSED)
        ended(7, Ending.PASSED, chargesUsed = 1)
        assertEquals(Streak(days = 7, charges = 1), streakOf(history))
    }

    @Test
    fun aChargeUsedByALaterAlarmOfTheDayIsGoneToo() {
        for (day in 1..3) ended(day, Ending.PASSED)
        ended(3, Ending.WAITED, hour = 9, chargesUsed = 1)
        assertEquals(Streak(days = 3, charges = 0), streakOf(history))
    }
}
