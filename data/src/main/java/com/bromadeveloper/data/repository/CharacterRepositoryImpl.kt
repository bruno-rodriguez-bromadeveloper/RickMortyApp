package com.bromadeveloper.data.repository

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.data.local.CharacterCache
import com.bromadeveloper.data.remote.RickAndMortyApiService
import com.bromadeveloper.data.remote.mapper.toDomain
import com.bromadeveloper.data.remote.mapper.toDomainDetail
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.repository.CharacterRepository

/**
 * Production implementation of [CharacterRepository] combining Retrofit API data source and local [CharacterCache].
 *
 * @property apiService Retrofit API service for network requests.
 * @property cache Local thread-safe in-memory cache.
 */
class CharacterRepositoryImpl(
    private val apiService: RickAndMortyApiService,
    private val cache: CharacterCache
) : CharacterRepository {

    override suspend fun searchCharacters(query: String, page: Int): Resource<CharacterSearchPage> {
        return try {
            if (page == 1) {
                cache.get(query)?.let { cached ->
                    return Resource.Success(cached)
                }
            }

            val response = apiService.searchCharacters(query, page)
            when {
                response.isSuccessful -> {
                    response.body()?.let { body ->
                        val searchPage = body.toDomain()
                        if (page == 1) {
                            cache.put(query, searchPage)
                        }
                        Resource.Success(searchPage)
                    } ?: Resource.Error(Exception("Response body is null"))
                }
                response.code() == 404 -> {
                    val emptyPage = CharacterSearchPage(emptyList(), false, 0)
                    if (page == 1) {
                        cache.put(query, emptyPage)
                    }
                    Resource.Success(emptyPage)
                }
                else -> {
                    Resource.Error(Exception("Failed to fetch characters: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    override suspend fun getCharacterDetail(id: Int): Resource<CharacterDetail> {
        return try {
            val response = apiService.getCharacterDetail(id)
            if (response.isSuccessful) {
                response.body()?.let { body ->
                    Resource.Success(body.toDomainDetail())
                } ?: Resource.Error(Exception("Response body is null"))
            } else {
                Resource.Error(Exception("Failed to fetch character detail: ${response.code()}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }
}
