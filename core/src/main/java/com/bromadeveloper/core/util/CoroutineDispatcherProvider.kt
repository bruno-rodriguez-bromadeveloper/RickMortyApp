package com.bromadeveloper.core.util

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Provides coroutine dispatchers to decouple concurrency and enable deterministic unit testing.
 */
interface CoroutineDispatcherProvider {

    /**
     * Dispatcher optimized for disk and network I/O.
     */
    val io: CoroutineDispatcher

    /**
     * Dispatcher optimized for UI thread execution.
     */
    val main: CoroutineDispatcher

    /**
     * Dispatcher optimized for CPU-intensive work.
     */
    val default: CoroutineDispatcher
}

/**
 * Standard production implementation of [CoroutineDispatcherProvider] using standard Android coroutine dispatchers.
 */
class DefaultCoroutineDispatcherProvider : CoroutineDispatcherProvider {

    override val io: CoroutineDispatcher
        get() = Dispatchers.IO

    override val main: CoroutineDispatcher
        get() = Dispatchers.Main

    override val default: CoroutineDispatcher
        get() = Dispatchers.Default
}
