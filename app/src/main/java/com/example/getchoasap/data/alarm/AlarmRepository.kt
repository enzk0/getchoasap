package com.example.getchoasap.data.alarm

import kotlinx.coroutines.flow.Flow
import java.time.ZonedDateTime
import com.example.getchoasap.data.OneAtATime

class AlarmRepository(
    private val dao: AlarmDao,
    private val alarmClock: AlarmClock,
    private val now: () -> ZonedDateTime = { ZonedDateTime.now() },
) {
    val alarms: Flow<List<Alarm>> = dao.getAll()
    private val changes = OneAtATime()

    suspend fun save(alarm: Alarm) = changes.run { write(alarm) }

    suspend fun delete(alarm: Alarm) = changes.run {
        alarmClock.cancel(alarm.id)
        dao.delete(alarm)
    }

    suspend fun rang(id: Int): Alarm? = changes.run {
        val alarm = dao.getById(id)?.takeIf { it.enabled }
        if (alarm != null) {
            if (alarm.days.isEmpty()) write(alarm.copy(enabled = false)) else sync(alarm)
        }
        alarm
    }

    suspend fun restoreAll() = changes.run {
        dao.getEnabled().forEach { sync(it) }
    }

    private suspend fun write(alarm: Alarm) {
        val saved = if (alarm.id == 0) {
            alarm.copy(id = dao.insert(alarm).toInt())
        } else {
            dao.update(alarm)
            alarm
        }
        sync(saved)
    }

    private fun sync(alarm: Alarm) {
        if (alarm.enabled) {
            alarmClock.set(alarm.id, triggerAtMillis(alarm))
        } else {
            alarmClock.cancel(alarm.id)
        }
    }

    private fun triggerAtMillis(alarm: Alarm): Long {
        val current = now()
        return nextTrigger(alarm, current.toLocalDateTime())
            .atZone(current.zone)
            .toInstant()
            .toEpochMilli()
    }
}
