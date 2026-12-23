package com.example.getchoasap.wakeup

interface NextRingClock {
    fun set(triggerAtMillis: Long)
    fun cancel()
}
