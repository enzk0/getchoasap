package com.example.getchoasap.stopwatch

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class StopwatchViewModel : ViewModel() {
    var stopwatch by mutableStateOf(Stopwatch())
        private set

    fun start() {
        stopwatch = stopwatch.start(SystemClock.elapsedRealtime())
    }

    fun pause() {
        stopwatch = stopwatch.pause(SystemClock.elapsedRealtime())
    }

    fun lap() {
        stopwatch = stopwatch.lap(SystemClock.elapsedRealtime())
    }

    fun reset() {
        stopwatch = Stopwatch()
    }
}
