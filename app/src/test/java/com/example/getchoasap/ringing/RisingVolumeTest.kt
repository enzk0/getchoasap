package com.example.getchoasap.ringing

import org.junit.Assert.assertEquals
import org.junit.Test

class RisingVolumeTest {
    @Test
    fun itStartsAtOneFifth() {
        assertEquals(0.2f, risingVolume(0), 0.001f)
    }

    @Test
    fun halfwayItIsHalfwayToFull() {
        assertEquals(0.6f, risingVolume(15_000), 0.001f)
    }

    @Test
    fun itIsFullAfterThirtySecondsAndStaysThere() {
        assertEquals(1f, risingVolume(30_000), 0f)
        assertEquals(1f, risingVolume(300_000), 0f)
    }
}
