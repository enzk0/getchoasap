package com.example.getchoasap.timer

import com.example.getchoasap.data.time.Timer
import java.util.Locale

val Timer.name: String
    get() = label ?: "${timerTextOf(lengthMs)} timer"

fun timerTextOf(remainingMs: Long): String {
    val total = (remainingMs + 999) / 1000
    val short = String.format(Locale.US, "%02d:%02d", total / 60 % 60, total % 60)
    return if (total >= 3600) "${total / 3600}:$short" else short
}

fun lengthOf(digits: String): Long {
    val padded = digits.padStart(6, '0')
    val (hours, minutes, seconds) = padded.chunked(2).map { it.toLong() }
    return (hours * 3600 + minutes * 60 + seconds) * 1000
}
