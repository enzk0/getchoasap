package com.example.getchoasap.ringing

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri

interface PlayingSound {
    fun setVolume(volume: Float)
    fun stop()
}

class AlarmSound(
    private val playChosen: (ringtone: String, volume: Float, onFailed: () -> Unit) -> PlayingSound,
    playDefault: (type: Int, volume: Float, onFailed: () -> Unit) -> PlayingSound,
    playBeep: () -> PlayingSound
) {
    constructor(context: Context) : this(
        playChosen = { ringtone, volume, onFailed -> loop(context, ringtone.toUri(), volume, onFailed) },
        playDefault = { type, volume, onFailed ->
            loop(context, RingtoneManager.getDefaultUri(type), volume, onFailed)
        },
        playBeep = ::loopBeep
    )

    private val defaults = listOf<(onFailed: () -> Unit) -> PlayingSound>(
        { onFailed -> playDefault(RingtoneManager.TYPE_ALARM, volume, onFailed) },
        { onFailed -> playDefault(RingtoneManager.TYPE_RINGTONE, volume, onFailed) },
        { playBeep() }
    )
    private var sounds = defaults
    private var volume = 1f
    private var playing: PlayingSound? = null

    fun start(ringtone: String? = null) {
        if (playing != null) return
        val chosen = ringtone?.let { { onFailed: () -> Unit -> playChosen(it, volume, onFailed) } }
        sounds = listOfNotNull(chosen) + defaults
        playFrom(0)
    }

    fun setVolume(volume: Float) {
        this.volume = volume
        playing?.setVolume(volume)
    }

    fun stop() {
        playing?.stop()
        playing = null
    }

    private fun playFrom(index: Int) {
        val play = sounds.getOrNull(index) ?: return
        var sound: PlayingSound? = null
        val playNext = {
            if (playing === sound) {
                stop()
                playFrom(index + 1)
            }
        }
        sound = tryToPlay { play(playNext) }
        playing = sound
        if (sound == null) playFrom(index + 1)
    }

    private fun tryToPlay(play: () -> PlayingSound): PlayingSound? =
        try {
            play()
        } catch (e: Exception) {
            null
        }
}

private fun loop(context: Context, sound: Uri?, volume: Float, onFailed: () -> Unit): PlayingSound {
    val player = MediaPlayer()
    try {
        player.setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        )
        player.setDataSource(context, requireNotNull(sound))
        player.isLooping = true
        player.setVolume(volume, volume)
        player.setOnErrorListener { _, what, extra ->
            Log.w("Alarm", "$sound stopped playing: $what, $extra")
            onFailed()
            true
        }
        player.prepare()
        player.start()
    } catch (e: Exception) {
        Log.w("Alarm", "$sound can't play", e)
        player.release()
        throw e
    }
    return object : PlayingSound {
        override fun setVolume(volume: Float) = player.setVolume(volume, volume)
        override fun stop() = player.release()
    }
}

private fun loopBeep(): PlayingSound {
    val tone = ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
    tone.startTone(ToneGenerator.TONE_SUP_BUSY)
    return object : PlayingSound {
        override fun setVolume(volume: Float) {}
        override fun stop() = tone.release()
    }
}
