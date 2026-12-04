package com.bromadeveloper.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [Resource].
 */
class ResourceTest {

    @Test
    fun successResourceHoldsData() {
        val resource: Resource<String> = Resource.Success("Rick")
        val success = resource as Resource.Success
        assertEquals("Rick", success.data)
    }

    @Test
    fun errorResourceHoldsThrowable() {
        val exception = RuntimeException("Network error")
        val resource: Resource<String> = Resource.Error(exception)
        val error = resource as Resource.Error
        assertEquals(exception, error.throwable)
    }
}
