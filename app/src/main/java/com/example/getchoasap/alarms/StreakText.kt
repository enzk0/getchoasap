package com.example.getchoasap.alarms

import com.example.getchoasap.data.wakeup.Streak

fun streakTextOf(streak: Streak): String? {
    if (streak.days == 0 && streak.charges == 0) return null
    val days = "Streak: ${counted(streak.days, "day")}"
    return if (streak.charges == 0) days else "$days, ${counted(streak.charges, "extra snooze")}"
}

private fun counted(count: Int, noun: String) = if (count == 1) "1 $noun" else "$count ${noun}s"
