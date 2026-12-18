package com.example.getchoasap.motion

import kotlin.math.hypot

data class BodyPoint(val x: Float, val y: Float)

class MotionDetector(
    private val requiredMs: Long = 10_000,
    private val pauseAllowedMs: Long = 1_000,
    private val minMove: Float = 0.05f,
    private val windowMs: Long = 500
) {
    private val history = ArrayDeque<Pair<Long, Map<Int, BodyPoint>>>()
    var lastMove = 0f
        private set
    private var streakStart: Long? = null
    private var lastMoveTime = 0L

    fun update(points: Map<Int, BodyPoint>, timeMs: Long): Float {
        history.addLast(timeMs to points)
        while (history.size > 1 && timeMs - history[1].first >= windowMs) {
            history.removeFirst()
        }
        val (oldTime, oldPoints) = history.first()
        lastMove = if (timeMs - oldTime >= windowMs) averageMove(oldPoints, points) else 0f
        val moving = lastMove >= minMove

        if (moving) {
            lastMoveTime = timeMs
            if (streakStart == null) streakStart = timeMs
        } else if (timeMs - lastMoveTime > pauseAllowedMs) {
            streakStart = null
        }

        val start = streakStart ?: return 0f
        return ((timeMs - start).toFloat() / requiredMs).coerceAtMost(1f)
    }

    private fun averageMove(before: Map<Int, BodyPoint>, after: Map<Int, BodyPoint>): Float {
        val shared = before.keys intersect after.keys
        if (shared.isEmpty()) return 0f
        return shared.map { key ->
            val a = before.getValue(key)
            val b = after.getValue(key)
            hypot(b.x - a.x, b.y - a.y)
        }.average().toFloat()
    }
}
