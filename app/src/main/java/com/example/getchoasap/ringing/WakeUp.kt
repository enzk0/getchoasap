package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class WakeUp {
    private val _ring = MutableStateFlow<Ring?>(null)
    val ring: StateFlow<Ring?> = _ring.asStateFlow()

    fun start(alarm: Alarm) {
        _ring.update { current -> current ?: Ring(alarm) }
    }

    fun progress(ring: Ring, progress: Float) {
        if (progress >= 1f) _ring.compareAndSet(ring, null)
    }

    fun stop() {
        _ring.value = null
    }
}
