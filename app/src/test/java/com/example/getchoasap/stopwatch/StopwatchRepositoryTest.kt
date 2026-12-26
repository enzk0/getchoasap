package com.example.getchoasap.stopwatch

import com.example.getchoasap.data.TestStopwatchDao
import com.example.getchoasap.data.time.Moment
import com.example.getchoasap.data.time.Stopwatch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StopwatchRepositoryTest {
    private val dao = TestStopwatchDao()
    private var now = Moment(elapsedMs = 500_000, wallMs = 1_000_000_000, bootCount = 1)
    private val repository = newProcess()

    private fun newProcess() = StopwatchRepository(dao) { now }

    private fun timePasses(ms: Long) {
        now = now.copy(elapsedMs = now.elapsedMs + ms, wallMs = now.wallMs + ms)
    }

    @Test
    fun itStartsAsANewStopwatch() = runTest {
        assertEquals(Stopwatch(), repository.stopwatch.first())
    }

    @Test
    fun itKeepsCountingWhileTheAppIsClosed() = runTest {
        repository.start()
        timePasses(4_000)
        repository.lap()
        timePasses(56_000)
        val reopened = newProcess().stopwatch.first()
        assertEquals(60_000L, reopened.elapsed(now))
        assertEquals(4_000L, reopened.laps.single().lengthMs)
    }

    @Test
    fun itKeepsCountingThroughAReboot() = runTest {
        repository.start()
        timePasses(90_000)
        now = now.copy(elapsedMs = 20_000, bootCount = 2)
        assertEquals(90_000L, newProcess().stopwatch.first().elapsed(now))
    }

    @Test
    fun resettingClearsTheTimeAndTheLaps() = runTest {
        repository.start()
        timePasses(4_000)
        repository.lap()
        repository.reset()
        assertEquals(Stopwatch(), repository.stopwatch.first())
    }
}
