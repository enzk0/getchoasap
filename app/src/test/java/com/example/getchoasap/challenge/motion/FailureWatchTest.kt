package com.example.getchoasap.challenge.motion

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FailureWatchTest {
    private val watch = FailureWatch(allowedMs = 5_000)

    private fun failFor(fromMs: Long, toMs: Long): Boolean {
        var tooLong = false
        for (time in fromMs..toMs step 100) {
            tooLong = watch.failed(time)
        }
        return tooLong
    }

    @Test
    fun aShortRunOfFailuresIsAllowed() {
        assertFalse(failFor(10_000, 14_900))
    }

    @Test
    fun failingForTheWholeTimeIsTooLong() {
        assertTrue(failFor(10_000, 15_000))
    }

    @Test
    fun oneSuccessStartsOver() {
        failFor(10_000, 14_000)
        watch.succeeded()
        assertFalse(failFor(14_100, 19_000))
    }

    @Test
    fun aGapInFramesStartsOver() {
        failFor(10_000, 11_000)
        assertFalse(watch.failed(31_000))
    }
}
