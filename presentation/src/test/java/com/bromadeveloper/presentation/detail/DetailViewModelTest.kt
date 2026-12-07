package com.bromadeveloper.presentation.detail

import app.cash.turbine.test
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.usecase.GetCharacterDetailUseCase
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
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Comprehensive unit tests for [DetailViewModel] covering success and error corner cases using MockK and Turbine.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase = mockk()

    private val dispatcherProvider = object : CoroutineDispatcherProvider {
        override val io: CoroutineDispatcher get() = testDispatcher
        override val main: CoroutineDispatcher get() = testDispatcher
        override val default: CoroutineDispatcher get() = testDispatcher
    }

    private lateinit var viewModel: DetailViewModel

    @BeforeEach
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        viewModel = DetailViewModel(getCharacterDetailUseCase, dispatcherProvider)
    }

    @AfterEach
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun onLoadDetailUpdatesCharacterWhenSuccessfulWithTurbine() = runTest {
        val expectedDetail = CharacterDetail(1, "Rick", "Alive", "Human", "", "Male", "Earth", "Earth", "img")
        coEvery { getCharacterDetailUseCase(1) } returns Resource.Success(expectedDetail)

        viewModel.state.test {
            val initialState = awaitItem()
            assertFalse(initialState.isLoading)

            viewModel.onEvent(DetailContract.DetailEvent.OnLoadDetail(1))

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)

            val successState = awaitItem()
            assertFalse(successState.isLoading)
            assertNotNull(successState.character)
            assertEquals("Rick", successState.character?.name)
            assertEquals(null, successState.error)
        }
    }

    @Test
    fun onLoadDetailHandlesErrorGracefully() = runTest {
        val exception = RuntimeException("Character not found")
        coEvery { getCharacterDetailUseCase(999) } returns Resource.Error(exception)

        viewModel.state.test {
            awaitItem()

            viewModel.onEvent(DetailContract.DetailEvent.OnLoadDetail(999))

            awaitItem()

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals("Character not found", errorState.error)
        }
    }
}
