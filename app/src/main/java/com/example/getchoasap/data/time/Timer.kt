package com.example.getchoasap.data.time

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Timer(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val lengthMs: Long,
    val label: String? = null,
    @Embedded
    val count: PausableCount = PausableCount()
) {
    val isRunning: Boolean get() = count.isRunning

    fun start(now: Moment): Timer = copy(count = count.start(now))

    fun pause(now: Moment): Timer = if (isDone(now)) this else copy(count = count.pause(now))

    fun reset(): Timer = copy(count = PausableCount())

    fun remaining(now: Moment): Long = (lengthMs - count.elapsed(now)).coerceAtLeast(0)

    fun isDone(now: Moment): Boolean = remaining(now) == 0L
}
