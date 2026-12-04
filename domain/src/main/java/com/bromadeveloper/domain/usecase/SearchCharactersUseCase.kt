package com.bromadeveloper.domain.usecase

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.repository.CharacterRepository

/**
 * Use case responsible for searching characters by query and page.
 *
 * @property repository Repository providing character data operations.
 */
class SearchCharactersUseCase(
    private val repository: CharacterRepository
) {

    /**
     * Executes the search operation.
     *
     * @param query Search query string.
     * @param page Page number for pagination.
     * @return [Resource] wrapping [CharacterSearchPage].
     */
    suspend operator fun invoke(query: String, page: Int): Resource<CharacterSearchPage> {
        return repository.searchCharacters(query, page)
    }
}
