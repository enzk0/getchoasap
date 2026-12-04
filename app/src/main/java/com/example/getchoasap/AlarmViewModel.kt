package com.example.getchoasap

import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel

class AlarmViewModel : ViewModel() {
    val alarms = sampleAlarms.toMutableStateList()

    fun onToggle(alarm: Alarm, isOn: Boolean) {
        val index = alarms.indexOfFirst { it.id == alarm.id }
        if (index != -1) {
            alarms[index] = alarm.copy(enabled = isOn)
        }
    }

    fun addAlarm(hour: Int, min: Int) {
        val newId = (alarms.maxOfOrNull { it.id } ?: 0) + 1
        val newAlarm = Alarm(id = newId, hour = hour, minute = min)
        alarms.add(newAlarm)
    }
}

