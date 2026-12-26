package com.example.getchoasap.system

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.example.getchoasap.data.time.Moment

class PhoneTime(context: Context) {
    private val bootCount by lazy {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)
    }

    fun now() = Moment(
        elapsedMs = SystemClock.elapsedRealtime(),
        wallMs = System.currentTimeMillis(),
        bootCount = bootCount
    )
}
