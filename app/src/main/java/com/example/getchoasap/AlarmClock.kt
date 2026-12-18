package com.example.getchoasap

interface AlarmClock {
    fun set(id: Int, triggerAtMillis: Long)
    fun cancel(id: Int)
}
