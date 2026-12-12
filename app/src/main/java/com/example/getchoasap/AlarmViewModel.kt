package com.example.getchoasap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AlarmDatabase.getInstance(application).alarmDao()

    val alarms = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAlarm(hour: Int, min: Int, days: Set<DayOfWeek>, label: String? = null) {
        viewModelScope.launch {
            val alarm = Alarm(hour = hour, minute = min, label = label, days = days)
            val alarmId = dao.insert(alarm).toInt()
            scheduleAlarm(getApplication(), alarm.copy(id = alarmId))
        }
    }

    fun updateAlarm(alarm: Alarm) {
        viewModelScope.launch {
            dao.update(alarm)
            if (alarm.enabled) {
                scheduleAlarm(getApplication(), alarm)
            } else {
                cancelAlarm(getApplication(), alarm)
            }
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            cancelAlarm(getApplication(), alarm)
            dao.delete(alarm)
        }
    }

    fun onToggle(alarm: Alarm, isOn: Boolean) {
        viewModelScope.launch {
            dao.update(alarm.copy(enabled = isOn))
            if (isOn) {
                scheduleAlarm(getApplication(), alarm)
            } else {
                cancelAlarm(getApplication(), alarm)
            }
        }
    }
}

