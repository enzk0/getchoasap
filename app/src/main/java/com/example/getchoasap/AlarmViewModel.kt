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
}

