package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class Getcho {
    private val _alarm = MutableStateFlow<Alarm?>(null)
    val alarm: StateFlow<Alarm?> = _alarm.asStateFlow()

    fun start(alarm: Alarm) {
        _alarm.update { current -> current ?: alarm }
    }

    fun progress(progress: Float) {
        if (progress >= 1f) stop()
    }

    fun stop() {
        _alarm.value = null
    }
}
