package com.example.getchoasap.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(private val repository: AlarmRepository) : ViewModel() {
    val alarms = repository.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var draft by mutableStateOf<Alarm?>(null)
        private set

    init {
        viewModelScope.launch {
            repository.restoreAll()
        }
    }

    fun edit(alarm: Alarm) {
        draft = alarm
    }

    fun closeEditor() {
        draft = null
    }

    fun save(alarm: Alarm) {
        closeEditor()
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
                AlarmViewModel((this[APPLICATION_KEY] as GetchoasapApp).alarmRepository)
            }
        }
    }
}
