package com.example.getchoasap.data.time

import androidx.room.Embedded

data class PausableCount(
    val countedMs: Long = 0,
    @Embedded(prefix = "since_")
    val runningSince: Moment? = null
) {
    val isRunning: Boolean get() = runningSince != null

    fun start(now: Moment): PausableCount = if (isRunning) this else copy(runningSince = now)

    fun pause(now: Moment): PausableCount = PausableCount(countedMs = elapsed(now))

    fun elapsed(now: Moment): Long = countedMs + (runningSince?.let { now.since(it) } ?: 0)
}
