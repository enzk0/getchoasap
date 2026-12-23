package com.example.getchoasap.ringing

import com.example.getchoasap.challenge.MathChallenge
import com.example.getchoasap.data.Alarm
import com.example.getchoasap.data.ChallengeType
import com.example.getchoasap.data.SavedWakeUp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

const val RING_LENGTH_MS = 5 * 60_000L

class Ring(val wakeUp: SavedWakeUp, val snoozesLeft: Int, firstChallenge: ChallengeType, startedMs: Long) {
    val alarm: Alarm = wakeUp.alarm
    val isFirst: Boolean = wakeUp.snoozesUsed == 0
    private val wait = StopWait()
    private var endsMs = startedMs + RING_LENGTH_MS
    var challengeUnavailable = false
    private val _challengeStarted = MutableStateFlow(false)
    val challengeStarted: StateFlow<Boolean> = _challengeStarted.asStateFlow()
    private val _challenge = MutableStateFlow(firstChallenge)
    val challenge: StateFlow<ChallengeType> = _challenge.asStateFlow()
    var math = MathChallenge()
        private set

    fun startChallenge(nowMs: Long) {
        if (challengeStarted.value) return
        _challengeStarted.value = true
        endsMs = nowMs + RING_LENGTH_MS
        wait.resume(nowMs)
    }

    fun switchChallenge() {
        _challenge.value = if (challenge.value == ChallengeType.MOTION) ChallengeType.MATH else ChallengeType.MOTION
        math = MathChallenge()
        challengeUnavailable = false
    }

    fun screenShown(nowMs: Long) {
        if (challengeStarted.value) wait.resume(nowMs)
    }

    fun screenHidden(nowMs: Long) {
        wait.pause(nowMs)
    }

    fun untilStop(nowMs: Long): Long = wait.remaining(nowMs)

    fun untilGiveUp(nowMs: Long): Long = (endsMs - nowMs).coerceAtLeast(0)
}
