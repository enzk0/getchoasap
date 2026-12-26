package com.example.getchoasap.stopwatch

import com.example.getchoasap.data.OneAtATime
import com.example.getchoasap.data.time.Moment
import com.example.getchoasap.data.time.Stopwatch
import com.example.getchoasap.data.time.StopwatchDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class StopwatchRepository(private val dao: StopwatchDao, private val now: () -> Moment) {
    val stopwatch: Flow<Stopwatch> = dao.get().map { saved -> saved ?: Stopwatch() }
    private val changes = OneAtATime()

    suspend fun start() = change { current, now -> current.start(now) }

    suspend fun pause() = change { current, now -> current.pause(now) }

    suspend fun lap() = change { current, now -> current.lap(now) }

    suspend fun reset() = change { _, _ -> Stopwatch() }

    private suspend fun change(work: (Stopwatch, Moment) -> Stopwatch) {
        val tapped = now()
        changes.run { dao.save(work(stopwatch.first(), tapped)) }
    }
}
