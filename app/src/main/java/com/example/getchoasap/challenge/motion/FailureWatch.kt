package com.example.getchoasap.challenge.motion

class FailureWatch(private val allowedMs: Long = 5_000) {
    private var failingSince: Long? = null
    private var lastFailureTime = 0L

    fun succeeded() {
        failingSince = null
    }

    fun failed(timeMs: Long): Boolean {
        if (timeMs - lastFailureTime > allowedMs) failingSince = null
        lastFailureTime = timeMs
        val since = failingSince ?: timeMs
        failingSince = since
        return timeMs - since >= allowedMs
    }
}
