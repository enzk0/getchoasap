package com.example.getchoasap.data

import com.example.getchoasap.schedule.AlarmClock
import com.example.getchoasap.schedule.nextTrigger
import kotlinx.coroutines.flow.Flow
import java.time.ZonedDateTime

class AlarmRepository(
    private val dao: AlarmDao,
    private val alarmClock: AlarmClock,
    private val now: () -> ZonedDateTime = { ZonedDateTime.now() },
) {
    val alarms: Flow<List<Alarm>> = dao.getAll()

    suspend fun save(alarm: Alarm) {
        val saved = if (alarm.id == 0) {
            alarm.copy(id = dao.insert(alarm).toInt())
        } else {
            dao.update(alarm)
            alarm
        }
        sync(saved)
    }

    suspend fun delete(alarm: Alarm) {
        alarmClock.cancel(alarm.id)
        dao.delete(alarm)
    }

    suspend fun rang(id: Int): Boolean {
        val alarm = dao.getById(id)
        if (alarm == null || !alarm.enabled) return false
        if (alarm.days.isEmpty()) {
            save(alarm.copy(enabled = false))
        } else {
            sync(alarm)
        }
        return true
    }

    suspend fun restoreAll() {
        dao.getEnabled().forEach { sync(it) }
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
