package com.example.getchoasap.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ConvertersTest {
    private val converters = Converters()

    @Test
    fun aDateAndTimeIsStoredAsReadableText() {
        assertEquals("2026-12-24T07:05", converters.fromDateTime(LocalDateTime.of(2026, 12, 24, 7, 5)))
    }

    @Test
    fun storedTextBecomesTheSameDateAndTime() {
        assertEquals(LocalDateTime.of(2026, 12, 24, 7, 5, 9), converters.toDateTime("2026-12-24T07:05:09"))
    }

    @Test
    fun lapTimesComeBackAsTheyWere() {
        assertEquals(listOf(4_000L, 10_500L), converters.toTimes(converters.fromTimes(listOf(4_000L, 10_500L))))
        assertEquals(emptyList<Long>(), converters.toTimes(converters.fromTimes(emptyList())))
    }
}
