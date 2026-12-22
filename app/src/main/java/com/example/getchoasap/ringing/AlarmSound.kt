package com.example.getchoasap.ringing

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.util.Log

class AlarmSound(
    private val playDefault: (type: Int) -> () -> Unit,
    private val playBeep: () -> () -> Unit
) {
    constructor(context: Context) : this(
        playDefault = { type -> loopDefaultSound(context, type) },
        playBeep = ::loopBeep
    )

    private var stopPlaying: (() -> Unit)? = null

    fun start() {
        if (stopPlaying != null) return
        stopPlaying = tryToPlay { playDefault(RingtoneManager.TYPE_ALARM) }
            ?: tryToPlay { playDefault(RingtoneManager.TYPE_RINGTONE) }
            ?: tryToPlay(playBeep)
    }

    fun stop() {
        stopPlaying?.invoke()
        stopPlaying = null
    }

    private fun tryToPlay(play: () -> () -> Unit): (() -> Unit)? =
        try {
            play()
        } catch (e: Exception) {
            null
        }
}

private fun loopDefaultSound(context: Context, type: Int): () -> Unit {
    val player = MediaPlayer()
    try {
        player.setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        )
        player.setDataSource(context, RingtoneManager.getDefaultUri(type))
        player.isLooping = true
        player.prepare()
        player.start()
    } catch (e: Exception) {
        Log.w("Alarm", "default sound of type $type can't play", e)
        player.release()
        throw e
    }
    return player::release
}

private fun loopBeep(): () -> Unit {
    val tone = ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
    tone.startTone(ToneGenerator.TONE_SUP_BUSY)
    return tone::release
}
