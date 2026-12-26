package com.example.getchoasap.data.time

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Stopwatch(
    @PrimaryKey
    val id: Int = 1,
    @Embedded
    val count: PausableCount = PausableCount(),
    val lapEnds: List<Long> = emptyList()
) {
    val isRunning: Boolean get() = count.isRunning

    val laps: List<Lap>
        get() = lapEnds.mapIndexed { index, end ->
            Lap(number = index + 1, lengthMs = end - (lapEnds.getOrNull(index - 1) ?: 0), endedAtMs = end)
        }

    fun start(now: Moment): Stopwatch = copy(count = count.start(now))

    fun pause(now: Moment): Stopwatch = copy(count = count.pause(now))

    fun lap(now: Moment): Stopwatch = if (isRunning) copy(lapEnds = lapEnds + elapsed(now)) else this

    fun elapsed(now: Moment): Long = count.elapsed(now)
}

data class Lap(val number: Int, val lengthMs: Long, val endedAtMs: Long)
