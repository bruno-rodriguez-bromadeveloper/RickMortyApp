package com.bromadeveloper.data.repository

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.data.local.CharacterCache
import com.bromadeveloper.data.remote.RickAndMortyApiService
import com.bromadeveloper.data.remote.dto.CharacterDto
import com.bromadeveloper.data.remote.dto.CharacterResponseDto
import com.bromadeveloper.data.remote.dto.PageInfoResponseDto
import com.bromadeveloper.domain.model.CharacterSearchPage
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import retrofit2.Response

/**
 * Comprehensive unit tests for [CharacterRepositoryImpl] covering cache hit, cache miss, 404 empty results, and network error corner cases.
 */
class CharacterRepositoryImplTest {

    private class FakeApiService(
        var searchResponse: Response<CharacterResponseDto> = Response.success(
            CharacterResponseDto(PageInfoResponseDto(0, 1, null, null), emptyList())
        ),
        var detailResponse: Response<CharacterDto> = Response.error(404, "".toResponseBody())
    ) : RickAndMortyApiService {
        var searchCallCount = 0

        override suspend fun searchCharacters(query: String, page: Int): Response<CharacterResponseDto> {
            searchCallCount++
            return searchResponse
        }

        override suspend fun getCharacterDetail(id: Int): Response<CharacterDto> {
            return detailResponse
        }
    }

    private class FakeTimeProvider : com.bromadeveloper.core.util.TimeProvider {
        override fun currentTimeMillis(): Long = 1000L
    }

    @Test
    fun searchCharactersReturnsFromCacheWhenAvailableAndPageOne() = runTest {
        val apiService = FakeApiService()
        val cache = CharacterCache(FakeTimeProvider(), ttlMillis = 5000L)
        val repository = CharacterRepositoryImpl(apiService, cache)

        val cachedPage = CharacterSearchPage(emptyList(), false, 1)
        cache.put("rick", cachedPage)

        val result = repository.searchCharacters("rick", 1)

        assertEquals(Resource.Success(cachedPage), result)
        assertEquals(0, apiService.searchCallCount)
    }

    @Test
    fun searchCharactersFetchesFromApiWhenCacheMiss() = runTest {
        val responseDto = CharacterResponseDto(
            PageInfoResponseDto(1, 1, null, null),
            emptyList()
        )
        val apiService = FakeApiService(searchResponse = Response.success(responseDto))
        val cache = CharacterCache(FakeTimeProvider(), ttlMillis = 5000L)
        val repository = CharacterRepositoryImpl(apiService, cache)

        val result = repository.searchCharacters("rick", 1)

        assertTrue(result is Resource.Success)
        assertEquals(1, apiService.searchCallCount)
    }

    @Test
    fun searchCharactersReturnsEmptyPageWhenApiResponseIs404() = runTest {
        val apiService = FakeApiService(
            searchResponse = Response.error(404, "".toResponseBody())
        )
        val cache = CharacterCache(FakeTimeProvider(), ttlMillis = 5000L)
        val repository = CharacterRepositoryImpl(apiService, cache)

        val result = repository.searchCharacters("nonexistent", 1)

        assertTrue(result is Resource.Success)
        assertEquals(0, (result as Resource.Success).data.results.size)
    }

    @Test
    fun searchCharactersReturnsErrorWhenApiResponseNotSuccessful() = runTest {
        val apiService = FakeApiService(
            searchResponse = Response.error(500, "".toResponseBody())
        )
        val cache = CharacterCache(FakeTimeProvider(), ttlMillis = 5000L)
        val repository = CharacterRepositoryImpl(apiService, cache)

        val result = repository.searchCharacters("rick", 1)

        assertTrue(result is Resource.Error)
    }
}
