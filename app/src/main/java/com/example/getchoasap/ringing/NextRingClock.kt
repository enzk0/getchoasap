package com.example.getchoasap.ringing

interface NextRingClock {
    fun set(triggerAtMillis: Long)
    fun cancel()
}
