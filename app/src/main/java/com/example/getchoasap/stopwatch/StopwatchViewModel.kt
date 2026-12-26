package com.example.getchoasap.stopwatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.getchoasap.GetchoasapApp
import com.example.getchoasap.data.time.Stopwatch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StopwatchViewModel(private val repository: StopwatchRepository) : ViewModel() {
    val stopwatch: StateFlow<Stopwatch?> = repository.stopwatch
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun start() = change { start() }

    fun pause() = change { pause() }

    fun lap() = change { lap() }

    fun reset() = change { reset() }

    private fun change(work: suspend StopwatchRepository.() -> Unit) {
        viewModelScope.launch { repository.work() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GetchoasapApp
                StopwatchViewModel(app.stopwatchRepository)
            }
        }
    }
}
