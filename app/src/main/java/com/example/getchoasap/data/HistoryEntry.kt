package com.example.getchoasap.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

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
    val challenge: ChallengeType = ChallengeType.MOTION,
)

enum class Ending { PASSED, WAITED, UNAVAILABLE, MISSED }

enum class ChallengeType { MOTION }
