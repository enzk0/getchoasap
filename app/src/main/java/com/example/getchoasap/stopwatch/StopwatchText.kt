package com.example.getchoasap.stopwatch

import java.util.Locale

fun stopwatchTextOf(elapsedMs: Long): String {
    val hours = elapsedMs / 3_600_000
    val minutes = elapsedMs / 60_000 % 60
    val seconds = elapsedMs / 1_000 % 60
    val hundredths = elapsedMs / 10 % 100
    val short = String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, hundredths)
    return if (hours > 0) "$hours:$short" else short
}
