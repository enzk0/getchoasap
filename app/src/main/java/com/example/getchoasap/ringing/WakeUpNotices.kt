package com.example.getchoasap.ringing

import com.example.getchoasap.data.Alarm

interface WakeUpNotices {
    fun quietUntil(nextRingAt: Long)
    fun clear()
    fun missed(alarm: Alarm)
}
