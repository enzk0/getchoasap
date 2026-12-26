package com.example.getchoasap.wakeup

import com.example.getchoasap.data.alarm.Alarm

interface WakeUpNotices {
    fun quietUntil(nextRingAt: Long)
    fun clear()
    fun missed(alarm: Alarm)
}
