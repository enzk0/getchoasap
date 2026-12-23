package com.example.getchoasap.ringing

class StopWait(private val lengthMs: Long = 30_000) {
    private var countedMs = 0L
    private var runningSince: Long? = null

    fun resume(nowMs: Long) {
        if (runningSince == null) runningSince = nowMs
    }

    fun pause(nowMs: Long) {
        countedMs = counted(nowMs)
        runningSince = null
    }

    fun remaining(nowMs: Long): Long = (lengthMs - counted(nowMs)).coerceAtLeast(0)

    private fun counted(nowMs: Long): Long = countedMs + (nowMs - (runningSince ?: nowMs))
}
