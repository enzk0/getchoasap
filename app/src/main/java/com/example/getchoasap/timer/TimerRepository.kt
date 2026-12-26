package com.example.getchoasap.timer

import com.example.getchoasap.data.OneAtATime
import com.example.getchoasap.data.alarm.AlarmClock
import com.example.getchoasap.data.time.Moment
import com.example.getchoasap.data.time.Timer
import com.example.getchoasap.data.time.TimerDao
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val EARLY_MS = 1_000L
private const val RING_LENGTH_MS = 5 * 60_000L

class TimerRepository(
    private val dao: TimerDao,
    private val clock: AlarmClock,
    alarmRings: Flow<Boolean>,
    private val now: () -> Moment
) {
    val timers: Flow<List<Timer>> = dao.getAll()
    private val _ringing = MutableStateFlow<List<Timer>>(emptyList())
    val ringing: StateFlow<List<Timer>> = _ringing.asStateFlow()
    val sounding: Flow<List<Timer>> =
        combine(ringing, alarmRings) { timers, alarmRings -> if (alarmRings) emptyList() else timers }
            .distinctUntilChanged()
    private val changes = OneAtATime()

    suspend fun add(lengthMs: Long, label: String? = null) = change { now ->
        val timer = Timer(lengthMs = lengthMs, label = label).start(now)
        sync(timer.copy(id = dao.insert(timer).toInt()), now)
    }

    suspend fun start(id: Int) = update(id) { timer, now -> timer.start(now) }

    suspend fun pause(id: Int) = update(id) { timer, now -> timer.pause(now) }

    suspend fun reset(id: Int) = update(id) { timer, _ -> timer.reset() }

    suspend fun delete(id: Int) = change {
        clock.cancel(id)
        silence(id)
        dao.getById(id)?.let { timer -> dao.delete(timer) }
    }

    suspend fun rang(id: Int) = change { now ->
        val timer = dao.getById(id)?.takeIf { it.isRunning }
        if (timer != null) {
            if (timer.remaining(now) > EARLY_MS) sync(timer, now) else ring(timer)
        }
    }

    suspend fun stopRinging() = change {
        for (timer in ringing.value) dao.update(timer.reset())
        beQuiet()
    }

    suspend fun restore() = change { now ->
        for (timer in timers.first()) sync(timer, now)
    }

    suspend fun goQuietInTime() = sounding.collectLatest { timers ->
        if (timers.isNotEmpty()) {
            delay(RING_LENGTH_MS)
            for (timer in timers) silence(timer.id)
        }
    }

    suspend fun ringWhileOpen(onRing: () -> Unit) = timers.collectLatest { all ->
        val counting = all.filter { it.isRunning && !it.isDone(now()) }
        coroutineScope {
            for (timer in counting) launch {
                delay(timer.remaining(now()))
                rang(timer.id)
                onRing()
            }
        }
    }

    fun beQuiet() {
        _ringing.value = emptyList()
    }

    private suspend fun update(id: Int, work: (Timer, Moment) -> Timer) = change { now ->
        dao.getById(id)?.let { timer ->
            val changed = work(timer, now)
            dao.update(changed)
            sync(changed, now)
            if (!changed.isRunning) silence(id)
        }
    }

    private fun ring(timer: Timer) {
        _ringing.update { others -> others.filter { it.id != timer.id } + timer }
    }

    private fun silence(id: Int) {
        _ringing.update { timers -> timers.filter { it.id != id } }
    }

    private fun sync(timer: Timer, now: Moment) {
        if (!timer.isRunning) {
            clock.cancel(timer.id)
        } else if (!timer.isDone(now)) {
            clock.set(timer.id, now.wallMs + timer.remaining(now))
        }
    }

    private suspend fun change(work: suspend (Moment) -> Unit) {
        val asked = now()
        changes.run { work(asked) }
    }
}
