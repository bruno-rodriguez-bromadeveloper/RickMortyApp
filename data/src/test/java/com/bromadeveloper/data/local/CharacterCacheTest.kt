package com.bromadeveloper.data.local

import com.bromadeveloper.core.util.TimeProvider
import com.bromadeveloper.domain.model.CharacterSearchPage
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Comprehensive unit tests for [CharacterCache] covering validity, TTL expiration, cache miss, and clearing.
 */
class CharacterCacheTest {

    private class FakeTimeProvider(var currentTime: Long) : TimeProvider {
        override fun currentTimeMillis(): Long = currentTime
    }

    @Test
    fun getReturnsDataWhenCacheIsValid() = runTest {
        val timeProvider = FakeTimeProvider(1000L)
        val cache = CharacterCache(timeProvider, ttlMillis = 5000L)
        val page = CharacterSearchPage(emptyList(), false, 1)

        cache.put("rick", page)

        val result = cache.get("rick")
        assertEquals(page, result)
    }

    @Test
    fun getReturnsNullWhenCacheIsExpired() = runTest {
        val timeProvider = FakeTimeProvider(1000L)
        val cache = CharacterCache(timeProvider, ttlMillis = 5000L)
        val page = CharacterSearchPage(emptyList(), false, 1)

        cache.put("rick", page)

        timeProvider.currentTime = 7000L
        val result = cache.get("rick")
        assertNull(result)
    }

    @Test
    fun getReturnsNullWhenQueryNotInCache() = runTest {
        val timeProvider = FakeTimeProvider(1000L)
        val cache = CharacterCache(timeProvider, ttlMillis = 5000L)

        val result = cache.get("morty")
        assertNull(result)
    }

    @Test
    fun clearEmptiesCache() = runTest {
        val timeProvider = FakeTimeProvider(1000L)
        val cache = CharacterCache(timeProvider, ttlMillis = 5000L)
        val page = CharacterSearchPage(emptyList(), false, 1)

        cache.put("rick", page)
        cache.clear()

        val result = cache.get("rick")
        assertNull(result)
    }
}
