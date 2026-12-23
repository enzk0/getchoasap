package com.example.getchoasap.ringing

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.util.Log

class AlarmSound(
    playDefault: (type: Int, onFailed: () -> Unit) -> () -> Unit,
    playBeep: () -> () -> Unit
) {
    constructor(context: Context) : this(
        playDefault = { type, onFailed -> loopDefaultSound(context, type, onFailed) },
        playBeep = ::loopBeep
    )

    private val sounds = listOf<(onFailed: () -> Unit) -> () -> Unit>(
        { onFailed -> playDefault(RingtoneManager.TYPE_ALARM, onFailed) },
        { onFailed -> playDefault(RingtoneManager.TYPE_RINGTONE, onFailed) },
        { playBeep() }
    )
    private var stopPlaying: (() -> Unit)? = null

    fun start() {
        if (stopPlaying == null) playFrom(0)
    }

    fun stop() {
        stopPlaying?.invoke()
        stopPlaying = null
    }

    private fun playFrom(index: Int) {
        val play = sounds.getOrNull(index) ?: return
        val playNext = {
            stop()
            playFrom(index + 1)
        }
        stopPlaying = tryToPlay { play(playNext) }
        if (stopPlaying == null) playFrom(index + 1)
    }

    private fun tryToPlay(play: () -> () -> Unit): (() -> Unit)? =
        try {
            play()
        } catch (e: Exception) {
            null
        }
}

private fun loopDefaultSound(context: Context, type: Int, onFailed: () -> Unit): () -> Unit {
    val player = MediaPlayer()
    try {
        player.setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
        )
        player.setDataSource(context, RingtoneManager.getDefaultUri(type))
        player.isLooping = true
        player.setOnErrorListener { _, what, extra ->
            Log.w("Alarm", "default sound of type $type stopped playing: $what, $extra")
            onFailed()
            true
        }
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
