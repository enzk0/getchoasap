package com.example.getchoasap.data

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.data.alarm.AlarmClock
import com.example.getchoasap.data.alarm.AlarmDao
import com.example.getchoasap.data.time.Stopwatch
import com.example.getchoasap.data.time.StopwatchDao
import com.example.getchoasap.data.time.Timer
import com.example.getchoasap.data.time.TimerDao
import com.example.getchoasap.data.wakeup.HistoryEntry
import com.example.getchoasap.data.wakeup.SavedWakeUp
import com.example.getchoasap.data.wakeup.WakeUpDao

class TestAlarmClock : AlarmClock {
    val scheduled = mutableMapOf<Int, Long>()

    override fun set(id: Int, triggerAtMillis: Long) {
        scheduled[id] = triggerAtMillis
    }

    override fun cancel(id: Int) {
        scheduled.remove(id)
    }
}

class TestAlarmDao : AlarmDao {
    val rows = MutableStateFlow<Map<Int, Alarm>>(emptyMap())
    var pause: CompletableDeferred<Unit>? = null
    private var nextId = 1

    override fun getAll(): Flow<List<Alarm>> =
        rows.map { it.values.sortedWith(compareBy({ alarm -> alarm.hour }, { alarm -> alarm.minute })) }

    override suspend fun getEnabled(): List<Alarm> =
        rows.value.values.filter { it.enabled }.also { pause?.await() }

    override suspend fun getById(id: Int): Alarm? = rows.value[id]

    override suspend fun insert(alarm: Alarm): Long {
        val id = nextId++
        rows.update { it + (id to alarm.copy(id = id)) }
        pause?.await()
        return id.toLong()
    }

    override suspend fun update(alarm: Alarm) {
        rows.update { it + (alarm.id to alarm) }
    }

    override suspend fun delete(alarm: Alarm) {
        rows.update { it - alarm.id }
    }
}

class TestWakeUpDao : WakeUpDao {
    var saved: SavedWakeUp? = null
    val history = mutableListOf<HistoryEntry>()

    override fun history(): Flow<List<HistoryEntry>> = flow { emit(history.toList()) }

    override suspend fun get(): SavedWakeUp? = saved

    override suspend fun save(wakeUp: SavedWakeUp) {
        saved = wakeUp
    }

    override suspend fun delete() {
        saved = null
    }

    override suspend fun insert(entry: HistoryEntry) {
        history.add(entry)
    }
}

class TestStopwatchDao : StopwatchDao {
    private val saved = MutableStateFlow<Stopwatch?>(null)

    override fun get(): Flow<Stopwatch?> = saved

    override suspend fun save(stopwatch: Stopwatch) {
        saved.value = stopwatch
    }
}

class TestTimerDao : TimerDao {
    private val rows = MutableStateFlow<Map<Int, Timer>>(emptyMap())
    private var nextId = 1

    override fun getAll(): Flow<List<Timer>> = rows.map { it.values.sortedBy { timer -> timer.id } }

    override suspend fun getById(id: Int): Timer? = rows.value[id]

    override suspend fun insert(timer: Timer): Long {
        val id = nextId++
        rows.update { it + (id to timer.copy(id = id)) }
        return id.toLong()
    }

    override suspend fun update(timer: Timer) {
        rows.update { it + (timer.id to timer) }
    }

    override suspend fun delete(timer: Timer) {
        rows.update { it - timer.id }
    }
}
