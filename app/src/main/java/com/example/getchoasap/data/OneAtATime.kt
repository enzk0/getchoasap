package com.example.getchoasap.data

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class OneAtATime {
    private val mutex = Mutex()

    suspend fun <T> run(work: suspend () -> T): T =
        withContext(NonCancellable) {
            mutex.withLock { work() }
        }
}
