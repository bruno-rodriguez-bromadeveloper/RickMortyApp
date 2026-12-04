package com.bromadeveloper.data.remote

import com.bromadeveloper.data.remote.dto.CharacterDto
import com.bromadeveloper.data.remote.dto.CharacterResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API service interface for querying the Rick and Morty REST API.
 */
interface RickAndMortyApiService {

    /**
     * Searches for characters by name query and page number.
     *
     * @param query Name filter query.
     * @param page Page number for pagination.
     * @return [CharacterResponseDto] wrapped in [Response].
     */
    @GET("character")
    suspend fun searchCharacters(
        @Query("name") query: String,
        @Query("page") page: Int
    ): Response<CharacterResponseDto>

    /**
     * Retrieves detailed information for a specific character by ID.
     *
     * @param id Character unique identifier.
     * @return [CharacterDto] wrapped in [Response].
     */
    @GET("character/{id}")
    suspend fun getCharacterDetail(
        @Path("id") id: Int
    ): Response<CharacterDto>
}
