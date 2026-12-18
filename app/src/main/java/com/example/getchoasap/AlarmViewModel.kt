package com.example.getchoasap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GetchoasapApp).alarmRepository

    val alarms = repository.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAlarm(hour: Int, min: Int, days: Set<DayOfWeek>, label: String? = null) {
        viewModelScope.launch {
            repository.save(Alarm(hour = hour, minute = min, label = label, days = days))
        }
    }

    fun updateAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.save(alarm)
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.delete(alarm)
        }
    }

    fun onToggle(alarm: Alarm, isOn: Boolean) {
        viewModelScope.launch {
            repository.save(alarm.copy(enabled = isOn))
        }
    }
}
