package com.example.getchoasap.wakeup

import android.os.SystemClock
import com.example.getchoasap.challenge.ChallengeState
import com.example.getchoasap.data.OneAtATime
import com.example.getchoasap.data.alarm.Alarm
import com.example.getchoasap.data.alarm.ChallengeChoice
import com.example.getchoasap.data.alarm.ChallengeType
import com.example.getchoasap.data.wakeup.Ending
import com.example.getchoasap.data.wakeup.HistoryEntry
import com.example.getchoasap.data.wakeup.SavedWakeUp
import com.example.getchoasap.data.wakeup.Streak
import com.example.getchoasap.data.wakeup.WakeUpDao
import com.example.getchoasap.data.wakeup.streakOf
import java.time.ZonedDateTime
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val DEFAULT_SNOOZES = 2
private const val SNOOZE_MS = 5 * 60_000L
private const val EARLY_MS = 1_000L

class WakeUp(
    private val dao: WakeUpDao,
    private val nextRing: NextRingClock,
    private val notices: WakeUpNotices,
    private val now: () -> ZonedDateTime = { ZonedDateTime.now() },
    private val elapsedMs: () -> Long = { SystemClock.elapsedRealtime() },
    private val random: Random = Random.Default,
) {
    private val _ring = MutableStateFlow<Ring?>(null)
    val ring: StateFlow<Ring?> = _ring.asStateFlow()
    val streak: Flow<Streak> = dao.history().map { history -> streakOf(history) }
    private val changes = OneAtATime()

    suspend fun start(alarm: Alarm) = changes.run {
        if (ring.value == null) {
            val saved = unfinished()
            if (saved != null) continueRinging(saved) else beginRing(alarm, now(), snoozesUsed = 0)
        }
    }

    suspend fun startChallenge(ring: Ring) = changeIfCurrent(ring) {
        if (!ring.challengeStarted.value) {
            saveRinging(ring, RING_LENGTH_MS, ring.challenge.value)
            ring.startChallenge(elapsedMs())
        }
    }

    suspend fun switchChallenge(ring: Ring) = changeIfCurrent(ring) {
        val other = ring.otherChallenge()
        saveRinging(ring, startedChallenge = other)
        ring.switchTo(other)
    }

    suspend fun report(ring: Ring, type: ChallengeType, state: ChallengeState) {
        if (type != ring.challenge.value) return
        ring.report(state)
        if (state is ChallengeState.Measuring && state.progress >= 1f) end(ring, Ending.PASSED)
    }

    suspend fun stop(ring: Ring) {
        end(ring, if (ring.challengeUnavailable) Ending.UNAVAILABLE else Ending.WAITED)
    }

    suspend fun snooze(ring: Ring) = changeIfCurrent(ring) {
        if (ring.snoozesLeft > 0) endRingQuietly(ring)
    }

    suspend fun giveUp(ring: Ring) = changeIfCurrent(ring) {
        if (ring.snoozesUsed < DEFAULT_SNOOZES) {
            endRingQuietly(ring)
        } else {
            miss(ring.saved(ringEndsAt = nowMs(), nextRingAt = null))
            _ring.value = null
        }
    }

    suspend fun ringAgain() = changes.run {
        val current = ring.value
        val saved = dao.get()
        when {
            current != null && current.untilGiveUp(elapsedMs()) > 0 -> saveRinging(current)
            saved?.nextRingAt != null && nowMs() >= saved.nextRingAt - EARLY_MS -> continueRinging(saved)
        }
    }

    suspend fun ringNow() = changes.run {
        if (ring.value == null) unfinished()?.let { saved -> continueRinging(saved) }
    }

    suspend fun restore() = changes.run {
        val current = ring.value
        if (current != null) saveRinging(current) else unfinished()?.let { saved -> beQuiet(saved) }
    }

    fun interrupt() {
        _ring.value = null
    }

    private suspend fun unfinished(): SavedWakeUp? {
        val saved = dao.get() ?: return null
        if (saved.nextRingAt == null || nowMs() > saved.nextRingAt + RING_LENGTH_MS) {
            nextRing.cancel()
            miss(saved)
            return null
        }
        return saved.copy(nextRingAt = minOf(saved.nextRingAt, nowMs() + RING_LENGTH_MS + SNOOZE_MS))
    }

    private suspend fun continueRinging(saved: SavedWakeUp) {
        val crashed = saved.startedChallenge != null
        val alarm = if (crashed) saved.alarm.copy(challenge = ChallengeChoice.MATH) else saved.alarm
        beginRing(alarm, saved.firstRing, saved.snoozesUsed + 1)
    }

    private suspend fun beginRing(alarm: Alarm, firstRing: ZonedDateTime, snoozesUsed: Int) {
        val ring = Ring(
            alarm = alarm,
            firstRing = firstRing,
            snoozesUsed = snoozesUsed,
            snoozesLeft = DEFAULT_SNOOZES + streak.first().charges - snoozesUsed,
            firstChallenge = alarm.challenge.type ?: ChallengeType.entries.random(random),
            startedMs = elapsedMs(),
            random = random
        )
        saveRinging(ring)
        notices.clear()
        _ring.value = ring
    }

    private suspend fun saveRinging(
        ring: Ring,
        untilGiveUpMs: Long = ring.untilGiveUp(elapsedMs()),
        startedChallenge: ChallengeType? = ring.challenge.value.takeIf { ring.challengeStarted.value }
    ) {
        val endsAt = nowMs() + untilGiveUpMs
        val nextRingAt = if (ring.snoozesUsed < DEFAULT_SNOOZES) endsAt + SNOOZE_MS else null
        saveAndBook(ring.saved(endsAt, nextRingAt).copy(startedChallenge = startedChallenge))
    }

    private suspend fun endRingQuietly(ring: Ring) {
        beQuiet(ring.saved(ringEndsAt = nowMs(), nextRingAt = nowMs() + SNOOZE_MS))
        _ring.value = null
    }

    private suspend fun beQuiet(saved: SavedWakeUp) {
        saveAndBook(saved)
        saved.nextRingAt?.let { notices.quietUntil(it) }
    }

    private suspend fun miss(saved: SavedWakeUp) {
        notices.clear()
        dao.end(historyOf(saved, Ending.MISSED, challenge = null))
        notices.missed(saved.alarm)
    }

    private suspend fun saveAndBook(wakeUp: SavedWakeUp) {
        dao.save(wakeUp)
        if (wakeUp.nextRingAt != null) nextRing.set(wakeUp.nextRingAt) else nextRing.cancel()
    }

    private suspend fun end(ring: Ring, ending: Ending) = changeIfCurrent(ring) {
        try {
            dao.end(historyOf(ring.saved(nowMs(), nextRingAt = null), ending, ring.challenge.value))
            nextRing.cancel()
        } finally {
            _ring.value = null
        }
    }

    private fun historyOf(
        wakeUp: SavedWakeUp,
        ending: Ending,
        challenge: ChallengeType?
    ) = HistoryEntry(
        firstRing = wakeUp.firstRing.toLocalDateTime(),
        ending = ending,
        minutesToEnd = ((wakeUp.ringEndsAt - wakeUp.firstRing.toInstant().toEpochMilli()) / 60_000).toInt().coerceAtLeast(0),
        snoozesUsed = wakeUp.snoozesUsed,
        chargesUsed = (wakeUp.snoozesUsed - DEFAULT_SNOOZES).coerceAtLeast(0),
        label = wakeUp.alarm.label,
        challenge = challenge
    )

    private fun nowMs(): Long = now().toInstant().toEpochMilli()

    private suspend fun changeIfCurrent(ring: Ring, work: suspend () -> Unit) = changes.run {
        if (_ring.value === ring) work()
    }
}

private fun Ring.saved(ringEndsAt: Long, nextRingAt: Long?) = SavedWakeUp(
    alarm = alarm,
    firstRing = firstRing,
    snoozesUsed = snoozesUsed,
    ringEndsAt = ringEndsAt,
    nextRingAt = nextRingAt
)
