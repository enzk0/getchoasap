package com.example.getchoasap.stopwatch

import com.example.getchoasap.data.Moment
import com.example.getchoasap.data.Stopwatch
import com.example.getchoasap.data.StopwatchDao
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class StopwatchRepository(private val dao: StopwatchDao, private val now: () -> Moment) {
    val stopwatch: Flow<Stopwatch> = dao.get().map { saved -> saved ?: Stopwatch() }
    private val oneAtATime = Mutex()

    suspend fun start() = change { current, now -> current.start(now) }

    suspend fun pause() = change { current, now -> current.pause(now) }

    suspend fun lap() = change { current, now -> current.lap(now) }

    suspend fun reset() = change { _, _ -> Stopwatch() }

    private suspend fun change(work: (Stopwatch, Moment) -> Stopwatch) {
        val tapped = now()
        withContext(NonCancellable) {
            oneAtATime.withLock { dao.save(work(stopwatch.first(), tapped)) }
        }
    }
}
