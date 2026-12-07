package com.bromadeveloper.domain.usecase

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.model.CharacterSummary
import com.bromadeveloper.domain.repository.CharacterRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Unit tests for [SearchCharactersUseCase].
 */
class SearchCharactersUseCaseTest {

    private class FakeCharacterRepository : CharacterRepository {
        var searchResult: Resource<CharacterSearchPage> = Resource.Success(
            CharacterSearchPage(emptyList(), false, 1)
        )

        override suspend fun searchCharacters(query: String, page: Int): Resource<CharacterSearchPage> {
            return searchResult
        }

        override suspend fun getCharacterDetail(id: Int): Resource<CharacterDetail> {
            throw NotImplementedError()
        }
    }

    @Test
    fun invokeCallsRepositorySearchCharacters() = runTest {
        val fakeRepo = FakeCharacterRepository()
        val expectedPage = CharacterSearchPage(
            listOf(CharacterSummary(1, "Rick", "Alive", "Human", "img")),
            false,
            1
        )
        fakeRepo.searchResult = Resource.Success(expectedPage)

        val useCase = SearchCharactersUseCase(fakeRepo)
        val result = useCase("Rick", 1)

        assertEquals(Resource.Success(expectedPage), result)
    }
}
