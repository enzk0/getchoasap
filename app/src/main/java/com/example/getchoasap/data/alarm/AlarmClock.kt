package com.example.getchoasap.data.alarm

interface AlarmClock {
    fun set(id: Int, triggerAtMillis: Long)
    fun cancel(id: Int)
}
