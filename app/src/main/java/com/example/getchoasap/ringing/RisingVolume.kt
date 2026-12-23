package com.example.getchoasap.ringing

private const val START_VOLUME = 0.2f
private const val RISE_MS = 30_000f

fun risingVolume(elapsedMs: Long): Float =
    (START_VOLUME + (1f - START_VOLUME) * elapsedMs / RISE_MS).coerceAtMost(1f)
