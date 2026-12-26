package com.example.getchoasap.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.data.time.Timer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TimerViewModel(private val timers: TimerRepository) : ViewModel() {
    val all: StateFlow<List<Timer>?> = timers.timers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun add(lengthMs: Long, label: String?) = change { add(lengthMs, label) }

    fun start(timer: Timer) = change { start(timer.id) }

    fun pause(timer: Timer) = change { pause(timer.id) }

    fun reset(timer: Timer) = change { reset(timer.id) }

    fun delete(timer: Timer) = change { delete(timer.id) }

    private fun change(work: suspend TimerRepository.() -> Unit) {
        viewModelScope.launch { timers.work() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GetchoasapApp
                TimerViewModel(app.timerRepository)
            }
        }
    }
}
