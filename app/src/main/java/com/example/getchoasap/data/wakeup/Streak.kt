package com.example.getchoasap.data.wakeup

private const val DAYS_PER_CHARGE = 3

data class Streak(val days: Int = 0, val charges: Int = 0)

fun streakOf(history: List<HistoryEntry>): Streak {
    var days = 0
    var earned = 0
    history.sortedBy { it.id }
        .distinctBy { it.firstRing.toLocalDate() }
        .sortedBy { it.firstRing }
        .forEach { decisive ->
            days = if (decisive.ending == Ending.PASSED) days + 1 else 0
            if (days > 0 && days % DAYS_PER_CHARGE == 0) earned++
        }
    return Streak(days, charges = (earned - history.sumOf { it.chargesUsed }).coerceAtLeast(0))
}
