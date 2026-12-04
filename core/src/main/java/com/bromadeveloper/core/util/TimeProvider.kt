package com.bromadeveloper.core.util

/**
 * Provides current epoch time in milliseconds to support deterministic testing of cache TTL and expiration.
 */
interface TimeProvider {

    /**
     * Returns the current epoch time in milliseconds.
     */
    fun currentTimeMillis(): Long
}

/**
 * Standard production implementation of [TimeProvider] delegating to [System.currentTimeMillis].
 */
class SystemTimeProvider : TimeProvider {

    override fun currentTimeMillis(): Long {
        return System.currentTimeMillis()
    }
}
