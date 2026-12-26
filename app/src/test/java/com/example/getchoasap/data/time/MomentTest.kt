package com.example.getchoasap.data.time

import org.junit.Assert.assertEquals
import org.junit.Test

class MomentTest {
    private val start = Moment(elapsedMs = 500_000, wallMs = 1_000_000_000, bootCount = 7)

    @Test
    fun itMeasuresTheTimeBetweenTwoMoments() {
        val later = Moment(elapsedMs = 560_000, wallMs = 1_000_060_000, bootCount = 7)
        assertEquals(60_000L, later.since(start))
    }

    @Test
    fun changingTheClockChangesNothing() {
        val later = Moment(elapsedMs = 560_000, wallMs = 1_003_660_000, bootCount = 7)
        assertEquals(60_000L, later.since(start))
    }

    @Test
    fun afterARebootTheClockDecides() {
        val later = Moment(elapsedMs = 20_000, wallMs = 1_000_090_000, bootCount = 8)
        assertEquals(90_000L, later.since(start))
    }

    @Test
    fun aClockSetBackDuringARebootNeverGivesLessThanZero() {
        val later = Moment(elapsedMs = 20_000, wallMs = 900_000_000, bootCount = 8)
        assertEquals(0L, later.since(start))
    }
}
