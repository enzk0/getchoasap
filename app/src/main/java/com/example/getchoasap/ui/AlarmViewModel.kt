package com.example.getchoasap.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.data.Alarm
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as GetchoasapApp).alarmRepository

    val alarms = repository.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.restoreAll()
        }
    }

    fun save(alarm: Alarm) {
        viewModelScope.launch {
            repository.save(alarm)
        }
    }

    fun delete(alarm: Alarm) {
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
