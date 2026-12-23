package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.Ending
import com.example.getchoasap.data.HistoryEntry
import com.example.getchoasap.motion.MotionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Duration
import java.time.ZonedDateTime

class WakeUp(
    private val now: () -> ZonedDateTime = { ZonedDateTime.now() },
    private val onEnded: (HistoryEntry) -> Unit,
) {
    private val _ring = MutableStateFlow<Ring?>(null)
    val ring: StateFlow<Ring?> = _ring.asStateFlow()

    fun start(alarm: Alarm) {
        _ring.update { current -> current ?: Ring(alarm, now()) }
    }

    fun report(ring: Ring, state: MotionState) {
        ring.challengeUnavailable = state is MotionState.Unavailable
        if (state is MotionState.Measuring && state.progress >= 1f) end(ring, Ending.PASSED)
    }

    fun stop(ring: Ring) {
        end(ring, if (ring.challengeUnavailable) Ending.UNAVAILABLE else Ending.WAITED)
    }

    fun cancel() {
        _ring.value = null
    }

    private fun end(ring: Ring, ending: Ending) {
        if (!_ring.compareAndSet(ring, null)) return
        onEnded(
            HistoryEntry(
                firstRing = ring.startedAt.toLocalDateTime(),
                ending = ending,
                minutesToEnd = Duration.between(ring.startedAt, now()).toMinutes().toInt().coerceAtLeast(0),
                label = ring.alarm.label
            )
        )
    }
}
