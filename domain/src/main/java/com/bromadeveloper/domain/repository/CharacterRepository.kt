package com.bromadeveloper.domain.repository

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage

/**
 * Repository interface defining data operations for Rick and Morty characters.
 */
interface CharacterRepository {

    /**
     * Searches for characters matching the given query [query] and page [page].
     *
     * @param query Search query string.
     * @param page Page number for pagination.
     * @return [Resource] wrapping [CharacterSearchPage].
     */
    suspend fun searchCharacters(query: String, page: Int): Resource<CharacterSearchPage>

    /**
     * Retrieves detailed information for a specific character by its [id].
     *
     * @param id Unique character identifier.
     * @return [Resource] wrapping [CharacterDetail].
     */
    suspend fun getCharacterDetail(id: Int): Resource<CharacterDetail>
}
