package com.bromadeveloper.data.local

import com.bromadeveloper.core.Constants
import com.bromadeveloper.core.util.TimeProvider
import com.bromadeveloper.domain.model.CharacterSearchPage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Thread-safe in-memory cache for character search results with Time-To-Live (TTL) expiration support.
 *
 * @property timeProvider Provider for current timestamp evaluation.
 * @property ttlMillis Time-To-Live duration in milliseconds.
 */
class CharacterCache(
    private val timeProvider: TimeProvider,
    private val ttlMillis: Long = Constants.CACHE_TTL_MILLIS
) {

    private data class CacheEntry(
        val data: CharacterSearchPage,
        val timestamp: Long
    )

    private val mutex = Mutex()
    private val cache = mutableMapOf<String, CacheEntry>()

    /**
     * Retrieves cached search results for the given [query] if present and not expired.
     *
     * @param query Search query string.
     * @return [CharacterSearchPage] if valid cache exists, or null otherwise.
     */
    suspend fun get(query: String): CharacterSearchPage? {
        return mutex.withLock {
            cache[query]?.let { entry ->
                val currentTime = timeProvider.currentTimeMillis()
                if (currentTime - entry.timestamp <= ttlMillis) {
                    entry.data
                } else {
                    cache.remove(query)
                    null
                }
            }
        }
    }

    /**
     * Stores search results for the given [query] with the current timestamp.
     *
     * @param query Search query string.
     * @param data [CharacterSearchPage] to cache.
     */
    suspend fun put(query: String, data: CharacterSearchPage) {
        mutex.withLock {
            val timestamp = timeProvider.currentTimeMillis()
            cache[query] = CacheEntry(data, timestamp)
        }
    }

    /**
     * Clears all entries from the cache.
     */
    suspend fun clear() {
        mutex.withLock {
            cache.clear()
        }
    }
}
