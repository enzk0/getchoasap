package com.example.getchoasap.data.alarm

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import com.example.getchoasap.data.TestAlarmClock
import com.example.getchoasap.data.TestAlarmDao

class AlarmRepositoryTest {
    private val dao = TestAlarmDao()
    private val clock = TestAlarmClock()
    private var now = LocalDateTime.of(2026, 12, 14, 6, 59)
    private var zone = ZoneOffset.UTC
    private val repository = AlarmRepository(dao, clock) { ZonedDateTime.of(now, zone) }

    private fun millis(time: LocalDateTime) = time.toInstant(ZoneOffset.UTC).toEpochMilli()

    @Test
    fun savingNewAlarmInsertsAndSchedulesIt() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))

        assertEquals(1, dao.rows.value.size)
        assertEquals(millis(LocalDateTime.of(2026, 12, 14, 7, 0)), clock.scheduled[1])
    }

    @Test
    fun savingEditedAlarmKeepsIdAndReschedules() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        repository.save(dao.rows.value.getValue(1).copy(hour = 8))

        assertEquals(1, dao.rows.value.size)
        assertEquals(8, dao.rows.value.getValue(1).hour)
        assertEquals(millis(LocalDateTime.of(2026, 12, 14, 8, 0)), clock.scheduled[1])
    }

    @Test
    fun savingDisabledAlarmCancelsIt() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        repository.save(dao.rows.value.getValue(1).copy(enabled = false))

        assertFalse(dao.rows.value.getValue(1).enabled)
        assertNull(clock.scheduled[1])
    }

    @Test
    fun deletingAlarmCancelsAndRemovesIt() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        repository.delete(dao.rows.value.getValue(1))

        assertTrue(dao.rows.value.isEmpty())
        assertNull(clock.scheduled[1])
    }

    @Test
    fun oneOffAlarmTurnsOffAfterRinging() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        now = LocalDateTime.of(2026, 12, 14, 7, 0)

        assertEquals(Alarm(id = 1, hour = 7, minute = 0), repository.rang(1))
        assertFalse(dao.rows.value.getValue(1).enabled)
        assertNull(clock.scheduled[1])
    }

    @Test
    fun repeatingAlarmIsScheduledForItsNextDayAfterRinging() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0, days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)))
        now = LocalDateTime.of(2026, 12, 14, 7, 0)

        assertEquals(dao.rows.value.getValue(1), repository.rang(1))
        assertTrue(dao.rows.value.getValue(1).enabled)
        assertEquals(millis(LocalDateTime.of(2026, 12, 16, 7, 0)), clock.scheduled[1])
    }

    @Test
    fun deletedAlarmDoesNotRing() = runBlocking {
        assertNull(repository.rang(42))
        assertTrue(clock.scheduled.isEmpty())
    }

    @Test
    fun disabledAlarmDoesNotRing() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0, enabled = false))

        assertNull(repository.rang(1))
    }

    @Test
    fun restoreAllSchedulesOnlyEnabledAlarms() = runBlocking {
        dao.insert(Alarm(hour = 7, minute = 0))
        dao.insert(Alarm(hour = 8, minute = 0, enabled = false))

        repository.restoreAll()

        assertEquals(setOf(1), clock.scheduled.keys)
    }

    @Test
    fun restoreAllAfterZoneChangeKeepsTheLocalTime() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        now = LocalDateTime.of(2026, 12, 14, 5, 0)
        zone = ZoneOffset.ofHours(8)

        repository.restoreAll()

        val sevenInNewZone = LocalDateTime.of(2026, 12, 14, 7, 0).toInstant(zone).toEpochMilli()
        assertEquals(mapOf(1 to sevenInNewZone), clock.scheduled)
    }

    @Test
    fun restoreAllAfterClockMovesPastTheAlarmUsesTomorrow() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        now = LocalDateTime.of(2026, 12, 14, 9, 0)

        repository.restoreAll()

        assertEquals(millis(LocalDateTime.of(2026, 12, 15, 7, 0)), clock.scheduled[1])
    }

    @Test
    fun aSaveCancelledHalfwayStillBooksTheAlarm() = runBlocking {
        val pause = CompletableDeferred<Unit>()
        dao.pause = pause
        val saving = launch(start = CoroutineStart.UNDISPATCHED) { repository.save(Alarm(hour = 7, minute = 0)) }

        saving.cancel()
        pause.complete(Unit)
        saving.join()

        assertEquals(setOf(1), dao.rows.value.keys)
        assertEquals(mapOf(1 to millis(LocalDateTime.of(2026, 12, 14, 7, 0))), clock.scheduled)
    }

    @Test
    fun anEditDuringARestoreKeepsTheNewTime() = runBlocking {
        repository.save(Alarm(hour = 7, minute = 0))
        val pause = CompletableDeferred<Unit>()
        dao.pause = pause
        val restoring = launch(start = CoroutineStart.UNDISPATCHED) { repository.restoreAll() }
        val saving = launch(start = CoroutineStart.UNDISPATCHED) { repository.save(Alarm(id = 1, hour = 9)) }

        pause.complete(Unit)
        restoring.join()
        saving.join()

        assertEquals(9, dao.rows.value.getValue(1).hour)
        assertEquals(mapOf(1 to millis(LocalDateTime.of(2026, 12, 14, 9, 0))), clock.scheduled)
    }
}
