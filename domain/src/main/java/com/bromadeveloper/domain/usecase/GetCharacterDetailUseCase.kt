package com.bromadeveloper.domain.usecase

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.repository.CharacterRepository

/**
 * Use case responsible for retrieving detailed information about a specific character.
 *
 * @property repository Repository providing character data operations.
 */
class GetCharacterDetailUseCase(
    private val repository: CharacterRepository
) {

    /**
     * Executes the detail retrieval operation.
     *
     * @param id Unique character identifier.
     * @return [Resource] wrapping [CharacterDetail].
     */
    suspend operator fun invoke(id: Int): Resource<CharacterDetail> {
        return repository.getCharacterDetail(id)
    }
}
