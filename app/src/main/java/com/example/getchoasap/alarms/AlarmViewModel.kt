package com.example.getchoasap.alarms

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.data.alarm.AlarmRepository
import com.example.getchoasap.data.wakeup.Streak
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val repository: AlarmRepository,
    streak: Flow<Streak>,
    onOpened: suspend () -> Unit
) : ViewModel() {
    val alarms = repository.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val streak = streak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Streak())

    var draft by mutableStateOf<Alarm?>(null)
        private set

    var copyingRingtone by mutableStateOf(false)
        private set

    private var copyJob: Job? = null

    init {
        viewModelScope.launch {
            onOpened()
        }
    }

    fun edit(alarm: Alarm) {
        draft = alarm
    }

    fun closeEditor() {
        copyJob?.cancel()
        copyingRingtone = false
        draft = null
    }

    fun copyRingtone(copy: suspend () -> String?) {
        copyingRingtone = true
        copyJob = viewModelScope.launch {
            val ringtone = copy()
            copyingRingtone = false
            if (ringtone != null) draft = draft?.copy(ringtone = ringtone)
        }
    }

    fun saveDraft(hour: Int, minute: Int) {
        val edited = draft ?: return
        save(
            edited.copy(
                hour = hour,
                minute = minute,
                label = edited.label?.trim()?.ifEmpty { null },
                enabled = true
            )
        )
        closeEditor()
    }

    fun save(alarm: Alarm) {
        viewModelScope.launch {
            repository.save(alarm)
        }
    }

    fun delete(alarm: Alarm) {
        closeEditor()
        viewModelScope.launch {
            repository.delete(alarm)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GetchoasapApp
                AlarmViewModel(app.alarmRepository, app.wakeUp.streak) {
                    app.restore()
                    app.deleteUnusedRingtones()
                }
            }
        }
    }
}
