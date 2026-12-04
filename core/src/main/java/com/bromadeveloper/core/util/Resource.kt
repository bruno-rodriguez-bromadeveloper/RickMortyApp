package com.bromadeveloper.core.util

/**
 * A generic sealed interface representing the outcome of data operations.
 */
sealed interface Resource<out T> {

    /**
     * Represents a successful operation outcome containing [data].
     */
    data class Success<T>(val data: T) : Resource<T>

    /**
     * Represents a failed operation outcome containing [throwable].
     */
    data class Error(val throwable: Throwable) : Resource<Nothing>
}
