package com.example.getchoasap.ringing

import android.os.SystemClock
import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.Ending
import com.example.getchoasap.data.HistoryEntry
import com.example.getchoasap.data.SavedWakeUp
import com.example.getchoasap.data.WakeUpDao
import com.example.getchoasap.motion.MotionState
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.ZonedDateTime

class WakeUp(
    private val dao: WakeUpDao,
    private val nextRing: NextRingClock,
    private val onMissed: (Alarm) -> Unit,
    private val now: () -> ZonedDateTime = { ZonedDateTime.now() },
    private val elapsedMs: () -> Long = { SystemClock.elapsedRealtime() },
) {
    private val _ring = MutableStateFlow<Ring?>(null)
    val ring: StateFlow<Ring?> = _ring.asStateFlow()
    private val oneAtATime = Mutex()

    suspend fun start(alarm: Alarm) = change {
        if (ring.value == null) beginRing(alarm, now(), snoozesUsed = 0)
    }

    suspend fun startChallenge(ring: Ring) = changeIfCurrent(ring) {
        ring.startChallenge(elapsedMs())
    }

    suspend fun report(ring: Ring, state: MotionState) {
        ring.challengeUnavailable = state is MotionState.Unavailable
        if (state is MotionState.Measuring && state.progress >= 1f) end(ring, Ending.PASSED)
    }

    suspend fun stop(ring: Ring) {
        end(ring, if (ring.challengeUnavailable) Ending.UNAVAILABLE else Ending.WAITED)
    }

    suspend fun ringAgain() {}

    fun interrupt() {
        _ring.value = null
    }

    private suspend fun beginRing(alarm: Alarm, firstRing: ZonedDateTime, snoozesUsed: Int) {
        val saved = SavedWakeUp(
            alarm = alarm,
            firstRing = firstRing,
            snoozesUsed = snoozesUsed,
            ringEndsAt = now().toInstant().toEpochMilli() + RING_LENGTH_MS,
            nextRingAt = null
        )
        dao.save(saved)
        _ring.value = Ring(saved, elapsedMs())
    }

    private suspend fun end(ring: Ring, ending: Ending) = changeIfCurrent(ring) {
        try {
            dao.end(historyOf(ring.wakeUp, ending))
        } finally {
            _ring.value = null
        }
    }

    private fun historyOf(wakeUp: SavedWakeUp, ending: Ending) = HistoryEntry(
        firstRing = wakeUp.firstRing.toLocalDateTime(),
        ending = ending,
        minutesToEnd = Duration.between(wakeUp.firstRing, now()).toMinutes().toInt().coerceAtLeast(0),
        snoozesUsed = wakeUp.snoozesUsed,
        label = wakeUp.alarm.label
    )

    private suspend fun changeIfCurrent(ring: Ring, work: suspend () -> Unit) = change {
        if (_ring.value === ring) work()
    }

    private suspend fun change(work: suspend () -> Unit) {
        withContext(NonCancellable) {
            oneAtATime.withLock { work() }
        }
    }
}
