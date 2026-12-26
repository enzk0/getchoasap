package com.example.getchoasap.data.wakeup

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime
import com.example.getchoasap.data.alarm.ChallengeType

@Entity
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val firstRing: LocalDateTime,
    val ending: Ending,
    val minutesToEnd: Int,
    val snoozesUsed: Int = 0,
    val chargesUsed: Int = 0,
    val label: String? = null,
    val challenge: ChallengeType? = null,
)

enum class Ending { PASSED, WAITED, UNAVAILABLE, MISSED }
