package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class Ring(val alarm: Alarm) {
    private val wait = StopWait()
    private val _challengeStarted = MutableStateFlow(false)
    val challengeStarted: StateFlow<Boolean> = _challengeStarted.asStateFlow()

    fun startChallenge(nowMs: Long) {
        _challengeStarted.value = true
        wait.resume(nowMs)
    }

    fun screenShown(nowMs: Long) {
        if (challengeStarted.value) wait.resume(nowMs)
    }

    fun screenHidden(nowMs: Long) {
        wait.pause(nowMs)
    }

    fun untilStop(nowMs: Long): Long = wait.remaining(nowMs)
}
