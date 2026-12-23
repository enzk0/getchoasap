package com.example.getchoasap.ringing

import android.media.RingtoneManager
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class AlarmSoundTest {
    private val log = mutableListOf<String>()
    private val missing = mutableSetOf<String>()
    private val failNow = mutableMapOf<String, () -> Unit>()
    private val startVolumes = mutableMapOf<String, Float>()

    private val sound = AlarmSound(
        playChosen = { ringtone, volume, onFailed ->
            failNow[ringtone] = onFailed
            startVolumes[ringtone] = volume
            play(ringtone)
        },
        playDefault = { type, volume, onFailed ->
            val name = if (type == RingtoneManager.TYPE_ALARM) "alarm" else "ringtone"
            failNow[name] = onFailed
            startVolumes[name] = volume
            play(name)
        },
        playBeep = { play("beep") }
    )

    private fun play(name: String): PlayingSound {
        log.add("try $name")
        if (name in missing) throw IOException("$name is missing")
        return object : PlayingSound {
            override fun setVolume(volume: Float) {
                log.add("$name at $volume")
            }

            override fun stop() {
                log.add("stop $name")
            }
        }
    }

    @Test
    fun theDefaultAlarmSoundComesFirst() {
        sound.start()
        assertEquals(listOf("try alarm"), log)
    }

    @Test
    fun theRingtoneReplacesAMissingAlarmSound() {
        missing.add("alarm")
        sound.start()
        sound.stop()
        assertEquals(listOf("try alarm", "try ringtone", "stop ringtone"), log)
    }

    @Test
    fun theBeepIsTheLastResort() {
        missing.addAll(listOf("alarm", "ringtone"))
        sound.start()
        sound.stop()
        assertEquals(listOf("try alarm", "try ringtone", "try beep", "stop beep"), log)
    }

    @Test
    fun nothingPlayableDoesNotThrow() {
        missing.addAll(listOf("alarm", "ringtone", "beep"))
        sound.start()
        sound.stop()
        assertEquals(listOf("try alarm", "try ringtone", "try beep"), log)
    }

    @Test
    fun aSecondStartKeepsTheSoundThatPlays() {
        sound.start()
        sound.start()
        sound.stop()
        assertEquals(listOf("try alarm", "stop alarm"), log)
    }

    @Test
    fun itCanStartAgainAfterAStop() {
        sound.start()
        sound.stop()
        sound.start()
        assertEquals(listOf("try alarm", "stop alarm", "try alarm"), log)
    }

    @Test
    fun aSoundThatFailsWhilePlayingIsReplacedByTheNext() {
        sound.start()
        failNow.getValue("alarm")()
        assertEquals(listOf("try alarm", "stop alarm", "try ringtone"), log)
    }

    @Test
    fun theBeepTakesOverWhenBothDefaultSoundsFailWhilePlaying() {
        sound.start()
        failNow.getValue("alarm")()
        failNow.getValue("ringtone")()
        assertEquals(
            listOf("try alarm", "stop alarm", "try ringtone", "stop ringtone", "try beep"),
            log
        )
    }

    @Test
    fun stopEndsTheReplacementSound() {
        sound.start()
        failNow.getValue("alarm")()
        sound.stop()
        assertEquals(listOf("try alarm", "stop alarm", "try ringtone", "stop ringtone"), log)
    }

    @Test
    fun theVolumeReachesTheSoundThatPlays() {
        sound.start()
        sound.setVolume(0.5f)
        assertEquals(listOf("try alarm", "alarm at 0.5"), log)
    }

    @Test
    fun aSoundStartsAtTheVolumeSetBefore() {
        sound.setVolume(0.2f)
        sound.start()
        assertEquals(0.2f, startVolumes["alarm"])
    }

    @Test
    fun aReplacementContinuesAtTheCurrentVolume() {
        sound.start()
        sound.setVolume(0.7f)
        failNow.getValue("alarm")()
        assertEquals(0.7f, startVolumes["ringtone"])
    }

    @Test
    fun aFailureAfterStopStartsNothing() {
        sound.start()
        sound.stop()
        failNow.getValue("alarm")()
        assertEquals(listOf("try alarm", "stop alarm"), log)
    }

    @Test
    fun theChosenRingtoneComesFirst() {
        sound.setVolume(0.2f)
        sound.start("song")
        assertEquals(listOf("try song"), log)
        assertEquals(0.2f, startVolumes["song"])
    }

    @Test
    fun aMissingRingtoneIsReplacedByTheDefaultAlarmSound() {
        missing.add("song")
        sound.start("song")
        assertEquals(listOf("try song", "try alarm"), log)
    }

    @Test
    fun aRingtoneThatBreaksWhilePlayingIsReplacedToo() {
        sound.start("song")
        failNow.getValue("song")()
        assertEquals(listOf("try song", "stop song", "try alarm"), log)
    }

    @Test
    fun theNextStartCanUseAnotherRingtone() {
        sound.start("song")
        sound.stop()
        sound.start()
        assertEquals(listOf("try song", "stop song", "try alarm"), log)
    }
}
