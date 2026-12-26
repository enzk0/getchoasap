package com.example.getchoasap.data

data class Moment(val elapsedMs: Long, val wallMs: Long, val bootCount: Int) {
    fun since(earlier: Moment): Long =
        if (bootCount == earlier.bootCount) elapsedMs - earlier.elapsedMs
        else (wallMs - earlier.wallMs).coerceAtLeast(0)
}
