package com.example.getchoasap.alarms

import com.example.getchoasap.data.TestAlarmClock
import com.example.getchoasap.data.TestAlarmDao
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.data.alarm.AlarmRepository
import com.example.getchoasap.data.wakeup.Streak
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek

@OptIn(ExperimentalCoroutinesApi::class)
class AlarmViewModelTest {
    private val dao = TestAlarmDao()
    private val alarmClock = TestAlarmClock()
    private lateinit var viewModel: AlarmViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = AlarmViewModel(AlarmRepository(dao, alarmClock), flowOf(Streak()), onOpened = {})
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun theEditorStartsClosed() {
        assertNull(viewModel.draft)
    }

    @Test
    fun theDraftKeepsTheLatestEdit() {
        val alarm = Alarm(id = 1, hour = 7)
        val edited = alarm.copy(label = "Gym", days = setOf(DayOfWeek.MONDAY))
        viewModel.edit(alarm)
        viewModel.edit(edited)

        assertEquals(edited, viewModel.draft)
    }

    @Test
    fun closingTheEditorDropsTheDraftWithoutSaving() {
        viewModel.edit(Alarm(hour = 7))
        viewModel.closeEditor()

        assertNull(viewModel.draft)
        assertEquals(emptyMap<Int, Alarm>(), dao.rows.value)
    }

    @Test
    fun savingStoresTheAlarmAndClosesTheEditor() {
        viewModel.edit(Alarm(hour = 7, label = "Gym"))
        viewModel.saveDraft(hour = 8, minute = 0)

        assertNull(viewModel.draft)
        assertEquals(listOf(Alarm(id = 1, hour = 8, label = "Gym")), dao.rows.value.values.toList())
    }

    @Test
    fun savingTheDraftTurnsTheAlarmOnAndTidiesItsLabel() {
        viewModel.edit(Alarm(hour = 7, label = " Gym ", enabled = false))
        viewModel.saveDraft(hour = 8, minute = 5)

        assertNull(viewModel.draft)
        assertEquals(listOf(Alarm(id = 1, hour = 8, minute = 5, label = "Gym")), dao.rows.value.values.toList())
    }

    @Test
    fun anEmptyLabelIsNoLabel() {
        viewModel.edit(Alarm(hour = 7, label = "  "))
        viewModel.saveDraft(hour = 7, minute = 0)

        assertNull(dao.rows.value.values.single().label)
    }

    @Test
    fun aCopiedRingtoneGoesIntoTheDraftWhenItIsReady() {
        val copy = CompletableDeferred<String?>()
        viewModel.edit(Alarm(hour = 7))
        viewModel.copyRingtone { copy.await() }
        assertTrue(viewModel.copyingRingtone)
        copy.complete("own.mp3")

        assertFalse(viewModel.copyingRingtone)
        assertEquals("own.mp3", viewModel.draft?.ringtone)
    }

    @Test
    fun aCopyForAClosedEditorDoesNotReachTheNextAlarm() {
        val copy = CompletableDeferred<String?>()
        viewModel.edit(Alarm(hour = 7))
        viewModel.copyRingtone { copy.await() }
        viewModel.closeEditor()
        viewModel.edit(Alarm(hour = 8))
        copy.complete("own.mp3")

        assertFalse(viewModel.copyingRingtone)
        assertNull(viewModel.draft?.ringtone)
    }

    @Test
    fun savingASwitchedOffAlarmCancelsItsBooking() {
        viewModel.save(Alarm(hour = 7))
        viewModel.save(Alarm(id = 1, hour = 7, enabled = false))

        assertEquals(emptyMap<Int, Long>(), alarmClock.scheduled)
    }

    @Test
    fun deletingRemovesTheAlarmAndClosesTheEditor() {
        val alarm = Alarm(id = runBlocking { dao.insert(Alarm(hour = 7)) }.toInt(), hour = 7)
        viewModel.edit(alarm)
        viewModel.delete(alarm)

        assertNull(viewModel.draft)
        assertEquals(emptyMap<Int, Alarm>(), dao.rows.value)
    }
}
