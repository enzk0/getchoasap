package com.example.getchoasap.system

import android.content.Context
import android.os.PowerManager

private const val AWAKE_MS = 10_000L

class StayAwake(context: Context) {
    private val lock = context.getSystemService(PowerManager::class.java)
        .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "getchoasap:ring")
        .apply { setReferenceCounted(false) }

    fun untilSoundStarts() = lock.acquire(AWAKE_MS)
}
