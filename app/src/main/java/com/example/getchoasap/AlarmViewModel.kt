package com.example.getchoasap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AlarmDatabase.getInstance(application).alarmDao()

    val alarms = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAlarm(hour: Int, min: Int) {
        viewModelScope.launch {
            dao.insert(Alarm(hour = hour, minute = min))
            scheduleTest(getApplication())
        }
    }

    fun onToggle(alarm: Alarm, isOn: Boolean) {
        viewModelScope.launch {
            dao.update(alarm.copy(enabled = isOn))
        }
    }
}

