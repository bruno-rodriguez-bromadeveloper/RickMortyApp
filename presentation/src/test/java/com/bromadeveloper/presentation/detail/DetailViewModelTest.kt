package com.bromadeveloper.presentation.detail

import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.repository.CharacterRepository
import com.bromadeveloper.domain.usecase.GetCharacterDetailUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [DetailViewModel].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private class TestDispatcherProvider(
        private val dispatcher: TestDispatcher
    ) : CoroutineDispatcherProvider {
        override val io: CoroutineDispatcher get() = dispatcher
        override val main: CoroutineDispatcher get() = dispatcher
        override val default: CoroutineDispatcher get() = dispatcher
    }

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

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun onLoadDetailUpdatesCharacterWhenSuccessful() = runTest {
        val repo = FakeCharacterRepository()
        val expectedDetail = CharacterDetail(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "img")
        repo.detailResult = Resource.Success(expectedDetail)

        val useCase = GetCharacterDetailUseCase(repo)
        val dispatcherProvider = TestDispatcherProvider(testDispatcher)
        val viewModel = DetailViewModel(useCase, dispatcherProvider)

        viewModel.onEvent(DetailContract.DetailEvent.OnLoadDetail(1))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNotNull(state.character)
        assertEquals("Rick", state.character?.name)
        assertEquals(null, state.error)
    }
}
