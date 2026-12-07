package com.bromadeveloper.presentation.search

import app.cash.turbine.test
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.model.CharacterSummary
import com.bromadeveloper.domain.repository.CharacterRepository
import com.bromadeveloper.domain.usecase.SearchCharactersUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Comprehensive unit tests for [SearchViewModel] covering success, error, blank query, and pagination corner cases.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val searchCharactersUseCase: SearchCharactersUseCase = mockk()

    private val dispatcherProvider = object : CoroutineDispatcherProvider {
        override val io: CoroutineDispatcher get() = testDispatcher
        override val main: CoroutineDispatcher get() = testDispatcher
        override val default: CoroutineDispatcher get() = testDispatcher
    }

    private lateinit var viewModel: SearchViewModel

    @BeforeEach
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        viewModel = SearchViewModel(searchCharactersUseCase, dispatcherProvider)
    }

    @AfterEach
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun initialCoreStateIsDefault() = runTest {
        val state = viewModel.state.value
        assertEquals("", state.query)
        assertFalse(state.isLoading)
        assertTrue(state.characters.isEmpty())
        assertEquals(null, state.error)
    }

    @Test
    fun searchEmitsLoadingAndSuccessStatesWithTurbine() = runTest {
        val summary = CharacterSummary(1, "Rick Sanchez", "Alive", "Human", "img")
        val page = CharacterSearchPage(listOf(summary), false, 1)

        coEvery { searchCharactersUseCase("Rick", 1) } returns Resource.Success(page)

        viewModel.state.test {
            val initialState = awaitItem()
            assertTrue(initialState.characters.isEmpty())

            viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged("Rick"))

            val queryState = awaitItem()
            assertEquals("Rick", queryState.query)

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)

            val successState = awaitItem()
            assertFalse(successState.isLoading)
            assertEquals(1, successState.characters.size)
            assertEquals("Rick Sanchez", successState.characters[0].name)
        }
    }

    @Test
    fun onQueryChangedHandlesErrorGracefullyWithMockk() = runTest {
        val exception = RuntimeException("Network error")
        coEvery { searchCharactersUseCase("Rick", 1) } returns Resource.Error(exception)

        viewModel.state.test {
            awaitItem()

            viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged("Rick"))

            awaitItem()
            awaitItem()

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertTrue(errorState.characters.isEmpty())
            assertEquals("Network error", errorState.error)
        }
    }

    @Test
    fun onQueryChangedWithBlankQueryResetsState() = runTest {
        viewModel.state.test {
            awaitItem()

            viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged("Rick"))
            awaitItem()

            viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged(""))

            val blankState = awaitItem()
            assertEquals("", blankState.query)
            assertFalse(blankState.isLoading)
            assertTrue(blankState.characters.isEmpty())
            assertEquals(null, blankState.error)
        }
    }

    @Test
    fun onLoadMoreAppendsCharactersWhenSuccessful() = runTest {
        val summary1 = CharacterSummary(1, "Rick", "Alive", "Human", "img")
        val summary2 = CharacterSummary(2, "Morty", "Alive", "Human", "img")

        coEvery { searchCharactersUseCase("Rick", 1) } returns Resource.Success(
            CharacterSearchPage(listOf(summary1), true, 2)
        )
        coEvery { searchCharactersUseCase("Rick", 2) } returns Resource.Success(
            CharacterSearchPage(listOf(summary2), false, 2)
        )

        viewModel.state.test {
            awaitItem()

            viewModel.onEvent(SearchContract.SearchEvent.OnQueryChanged("Rick"))
            awaitItem()
            awaitItem()
            val page1State = awaitItem()
            assertEquals(1, page1State.characters.size)
            assertEquals("Rick", page1State.characters[0].name)
            assertTrue(page1State.hasNextPage)

            viewModel.onEvent(SearchContract.SearchEvent.OnLoadMore)

            val pagingLoadingState = awaitItem()
            assertTrue(pagingLoadingState.isPagingLoading)

            val page2State = awaitItem()
            assertFalse(page2State.isPagingLoading)
            assertEquals(2, page2State.characters.size)
            assertEquals("Rick", page2State.characters[0].name)
            assertEquals("Morty", page2State.characters[1].name)
        }
    }
}
