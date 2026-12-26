package com.example.getchoasap.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomWarnings
import java.time.ZonedDateTime

@Entity
@SuppressWarnings(RoomWarnings.PRIMARY_KEY_FROM_EMBEDDED_IS_DROPPED)
data class SavedWakeUp(
    @PrimaryKey
    val id: Int = 1,
    @Embedded(prefix = "alarm_")
    val alarm: Alarm,
    val firstRing: ZonedDateTime,
    val snoozesUsed: Int,
    val ringEndsAt: Long,
    val nextRingAt: Long?,
    val startedChallenge: ChallengeType? = null,
)
