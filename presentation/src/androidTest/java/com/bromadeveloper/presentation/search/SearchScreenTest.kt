package com.bromadeveloper.presentation.search

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.*
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.domain.usecase.SearchCharactersUseCase
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI tests for [SearchScreen] using semantic test tags.
 */
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun searchScreenDisplaysTitleAndTextField() {
        val useCase: SearchCharactersUseCase = mockk(relaxed = true)
        val dispatcherProvider = object : CoroutineDispatcherProvider {
            override val io: CoroutineDispatcher get() = StandardTestDispatcher()
            override val main: CoroutineDispatcher get() = StandardTestDispatcher()
            override val default: CoroutineDispatcher get() = StandardTestDispatcher()
        }
        val viewModel = SearchViewModel(useCase, dispatcherProvider)

        composeTestRule.setContent {
            SearchScreen(
                viewModel = viewModel,
                onNavigateToDetail = {},
                onExit = {}
            )
        }

        composeTestRule.onNodeWithTag("search_top_bar_title").assertExists()
        composeTestRule.onNodeWithTag("search_text_field").performTextInput("Rick")
    }
}
