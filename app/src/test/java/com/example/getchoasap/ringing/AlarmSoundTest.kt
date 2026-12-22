package com.example.getchoasap.ringing

import android.media.RingtoneManager
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class AlarmSoundTest {
    private val log = mutableListOf<String>()
    private val missing = mutableSetOf<String>()

    private val sound = AlarmSound(
        playDefault = { type ->
            play(if (type == RingtoneManager.TYPE_ALARM) "alarm" else "ringtone")
        },
        playBeep = { play("beep") }
    )

    private fun play(name: String): () -> Unit {
        log.add("try $name")
        if (name in missing) throw IOException("$name is missing")
        return { log.add("stop $name") }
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
}
