package com.bromadeveloper.core

/**
 * Technical constants shared across modules.
 */
object Constants {

    /**
     * Base URL for the Rick and Morty public REST API.
     */
    const val BASE_URL: String = "https://rickandmortyapi.com/api/"

    /**
     * Cache Time-To-Live in milliseconds, set to 3 minutes.
     */
    const val CACHE_TTL_MILLIS: Long = 3 * 60 * 1000L

    /**
     * Network connection and read timeout in seconds.
     */
    const val NETWORK_TIMEOUT_SECONDS: Long = 30L
}
