package com.example.getchoasap.stopwatch

data class Stopwatch(
    private val countedMs: Long = 0,
    private val runningSince: Long? = null,
    val laps: List<Lap> = emptyList()
) {
    val isRunning: Boolean get() = runningSince != null

    fun start(nowMs: Long): Stopwatch = if (isRunning) this else copy(runningSince = nowMs)

    fun pause(nowMs: Long): Stopwatch = copy(countedMs = elapsed(nowMs), runningSince = null)

    fun lap(nowMs: Long): Stopwatch {
        if (!isRunning) return this
        val total = elapsed(nowMs)
        val before = laps.lastOrNull()?.endedAtMs ?: 0
        return copy(laps = laps + Lap(number = laps.size + 1, lengthMs = total - before, endedAtMs = total))
    }

    fun elapsed(nowMs: Long): Long = countedMs + (nowMs - (runningSince ?: nowMs))
}

data class Lap(val number: Int, val lengthMs: Long, val endedAtMs: Long)
