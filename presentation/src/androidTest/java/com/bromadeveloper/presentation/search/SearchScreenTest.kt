package com.bromadeveloper.presentation.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.domain.model.CharacterSearchPage
import com.bromadeveloper.domain.model.CharacterSummary
import com.bromadeveloper.domain.repository.CharacterRepository
import com.bromadeveloper.domain.usecase.SearchCharactersUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Comprehensive instrumented UI tests for [SearchScreen] testing state rendering, user input, and click interactions.
 */
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class TestDispatcherProvider(
        private val dispatcher: CoroutineDispatcher
    ) : CoroutineDispatcherProvider {
        override val io: CoroutineDispatcher get() = dispatcher
        override val main: CoroutineDispatcher get() = dispatcher
        override val default: CoroutineDispatcher get() = dispatcher
    }

    @Test
    fun searchScreenRendersTopBarAndTextField() {
        val useCase: SearchCharactersUseCase = mockk(relaxed = true)
        val dispatcherProvider = TestDispatcherProvider(StandardTestDispatcher())
        val viewModel = SearchViewModel(useCase, dispatcherProvider)

        composeTestRule.setContent {
            SearchScreen(
                viewModel = viewModel,
                onNavigateToDetail = {},
                onExit = {}
            )
        }

        composeTestRule.onNodeWithTag("search_top_bar_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("search_text_field").assertIsDisplayed()
    }

    @Test
    fun searchScreenTypesInputAndTriggersNavigationOnItemClick() {
        val summary = CharacterSummary(1, "Rick Sanchez", "Alive", "Human", "https://rickandmortyapi.com/api/character/avatar/1.jpeg")
        val repository: CharacterRepository = mockk()
        coEvery { repository.searchCharacters("Rick", 1) } returns com.bromadeveloper.core.util.Resource.Success(
            CharacterSearchPage(listOf(summary), false, 1)
        )

        val useCase = SearchCharactersUseCase(repository)
        val dispatcherProvider = TestDispatcherProvider(StandardTestDispatcher())
        val viewModel = SearchViewModel(useCase, dispatcherProvider)

        var clickedCharacterId = -1

        composeTestRule.setContent {
            SearchScreen(
                viewModel = viewModel,
                onNavigateToDetail = { characterId ->
                    clickedCharacterId = characterId
                },
                onExit = {}
            )
        }

        composeTestRule.onNodeWithTag("search_text_field").performTextInput("Rick")
        composeTestRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rick Sanchez").performClick()

        assertEquals(1, clickedCharacterId)
    }
}
