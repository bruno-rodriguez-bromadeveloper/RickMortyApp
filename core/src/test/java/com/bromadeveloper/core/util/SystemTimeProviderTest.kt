package com.bromadeveloper.core.util

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Unit tests for [SystemTimeProvider].
 */
class SystemTimeProviderTest {

    @Test
    fun currentTimeMillisReturnsValidTimestamp() {
        val provider = SystemTimeProvider()
        val before = System.currentTimeMillis()
        val time = provider.currentTimeMillis()
        val after = System.currentTimeMillis()

        assertTrue(time in before..after)
    }
}
