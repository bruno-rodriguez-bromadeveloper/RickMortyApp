package com.bromadeveloper.domain.usecase

import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.repository.CharacterRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Unit tests for [GetCharacterDetailUseCase].
 */
class GetCharacterDetailUseCaseTest {

    private class FakeCharacterRepository : CharacterRepository {
        var detailResult: Resource<CharacterDetail> = Resource.Success(
            CharacterDetail(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "img")
        )

        override suspend fun searchCharacters(query: String, page: Int): Resource<CharacterSearchPage> {
            throw NotImplementedError()
        }

        override suspend fun getCharacterDetail(id: Int): Resource<CharacterDetail> {
            return detailResult
        }
    }

    @Test
    fun invokeCallsRepositoryGetCharacterDetail() = runTest {
        val fakeRepo = FakeCharacterRepository()
        val expectedDetail = CharacterDetail(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "img")
        fakeRepo.detailResult = Resource.Success(expectedDetail)

        val useCase = GetCharacterDetailUseCase(fakeRepo)
        val result = useCase(1)

        assertEquals(Resource.Success(expectedDetail), result)
    }
}
