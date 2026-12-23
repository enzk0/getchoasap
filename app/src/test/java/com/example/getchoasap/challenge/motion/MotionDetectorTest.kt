package com.example.getchoasap.challenge.motion

import org.junit.Assert.assertEquals
import org.junit.Test

class MotionDetectorTest {
    private fun wrist(x: Float) = mapOf(1 to BodyPoint(x, 0.5f))

    private fun dance(detector: MotionDetector, fromMs: Long, toMs: Long): Float {
        var progress = 0f
        var time = fromMs
        var right = false
        while (time <= toMs) {
            progress = detector.update(wrist(if (right) 0.6f else 0.4f), time)
            right = !right
            time += 100
        }
        return progress
    }

    @Test
    fun standingStillMakesNoProgress() {
        val detector = MotionDetector(windowMs = 100)
        var progress = 0f
        for (time in 0L..5_000L step 100) {
            progress = detector.update(wrist(0.5f), time)
        }
        assertEquals(0f, progress)
    }

    @Test
    fun movingForTheRequiredTimeReachesFullProgress() {
        val detector = MotionDetector(requiredMs = 10_000, windowMs = 100)
        assertEquals(1f, dance(detector, 0, 10_100))
    }

    @Test
    fun movingForHalfTheTimeReachesHalfProgress() {
        val detector = MotionDetector(requiredMs = 10_000, windowMs = 100)
        assertEquals(0.5f, dance(detector, 0, 5_100), 0.02f)
    }

    @Test
    fun aShortPauseKeepsProgress() {
        val detector = MotionDetector(requiredMs = 10_000, pauseAllowedMs = 1_000, windowMs = 100)
        dance(detector, 0, 4_000)
        detector.update(wrist(0.4f), 4_500)
        assertEquals(1f, dance(detector, 4_600, 10_100))
    }

    @Test
    fun aLongPauseStartsOver() {
        val detector = MotionDetector(requiredMs = 10_000, pauseAllowedMs = 1_000, windowMs = 100)
        dance(detector, 0, 4_000)
        for (time in 4_100L..6_000L step 100) {
            detector.update(wrist(0.4f), time)
        }
        assertEquals(0.2f, dance(detector, 6_100, 8_100), 0.02f)
    }

    @Test
    fun aGapInFramesStartsOver() {
        val detector = MotionDetector(requiredMs = 10_000, pauseAllowedMs = 1_000, windowMs = 100)
        dance(detector, 0, 1_500)
        assertEquals(0f, detector.update(wrist(0.4f), 21_500), 0.02f)
    }

    @Test
    fun nobodyInViewMakesNoProgress() {
        val detector = MotionDetector(windowMs = 100)
        var progress = 0f
        for (time in 0L..3_000L step 100) {
            progress = detector.update(emptyMap(), time)
        }
        assertEquals(0f, progress)
    }

    @Test
    fun smallJitterDoesNotCountAsMoving() {
        val detector = MotionDetector()
        var progress = 0f
        var right = false
        for (time in 0L..12_000L step 33) {
            progress = detector.update(wrist(if (right) 0.51f else 0.49f), time)
            right = !right
        }
        assertEquals(0f, progress)
    }

    @Test
    fun steadyDancingCountsWithTheDefaultWindow() {
        val detector = MotionDetector()
        var progress = 0f
        for (time in 0L..11_000L step 33) {
            val x = if ((time / 300) % 2 == 0L) 0.3f else 0.7f
            progress = detector.update(wrist(x), time)
        }
        assertEquals(1f, progress)
    }
}
