package com.bromadeveloper.presentation.search

import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.model.CharacterSummary
import com.bromadeveloper.domain.repository.CharacterRepository
import com.bromadeveloper.domain.usecase.SearchCharactersUseCase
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SearchViewModel].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private class TestDispatcherProvider(
        private val dispatcher: TestDispatcher
    ) : CoroutineDispatcherProvider {
        override val io: CoroutineDispatcher get() = dispatcher
        override val main: CoroutineDispatcher get() = dispatcher
        override val default: CoroutineDispatcher get() = dispatcher
    }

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

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun initialCoreStateIsDefault() = runTest {
        val repo = FakeCharacterRepository()
        val useCase = SearchCharactersUseCase(repo)
        val dispatcherProvider = TestDispatcherProvider(testDispatcher)
        val viewModel = SearchViewModel(useCase, dispatcherProvider)

        val state = viewModel.state.value
        assertEquals("", state.query)
        assertFalse(state.isLoading)
        assertTrue(state.characters.isEmpty())
        assertEquals(null, state.error)
    }

    @Test
    fun onQueryChangedUpdatesCharactersWhenSuccessful() = runTest {
        val repo = FakeCharacterRepository()
        val expectedSummary = CharacterSummary(1, "Rick", "Alive", "Human", "img")
        repo.searchResult = Resource.Success(CharacterSearchPage(listOf(expectedSummary), false, 1))

        val useCase = SearchCharactersUseCase(repo)
        val dispatcherProvider = TestDispatcherProvider(testDispatcher)
        val viewModel = SearchViewModel(useCase, dispatcherProvider)

        viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged("Rick"))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("Rick", state.query)
        assertFalse(state.isLoading)
        assertEquals(1, state.characters.size)
        assertEquals("Rick", state.characters[0].name)
        assertEquals(null, state.error)
    }

    @Test
    fun onQueryChangedHandlesErrorGracefully() = runTest {
        val repo = FakeCharacterRepository()
        val exception = RuntimeException("Network error")
        repo.searchResult = Resource.Error(exception)

        val useCase = SearchCharactersUseCase(repo)
        val dispatcherProvider = TestDispatcherProvider(testDispatcher)
        val viewModel = SearchViewModel(useCase, dispatcherProvider)

        viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged("Rick"))
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("Rick", state.query)
        assertFalse(state.isLoading)
        assertTrue(state.characters.isEmpty())
        assertEquals("Network error", state.error)
    }
}
