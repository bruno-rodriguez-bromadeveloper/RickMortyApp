package com.bromadeveloper.presentation.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.domain.model.CharacterDetail
import com.bromadeveloper.domain.repository.CharacterRepository
import com.bromadeveloper.domain.usecase.GetCharacterDetailUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Comprehensive instrumented UI tests for [DetailScreen] testing detail attribute rendering and back navigation interaction.
 */
class DetailScreenTest {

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
    fun detailScreenDisplaysCharacterAttributesAndHandlesBackNavigation() {
        val detail = CharacterDetail(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "Genius",
            gender = "Male",
            originName = "Earth (C-137)",
            locationName = "Citadel of Ricks",
            image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
        )
        val repository: CharacterRepository = mockk()
        coEvery { repository.getCharacterDetail(1) } returns com.bromadeveloper.core.util.Resource.Success(detail)

        val useCase = GetCharacterDetailUseCase(repository)
        val dispatcherProvider = TestDispatcherProvider(StandardTestDispatcher())
        val viewModel = DetailViewModel(useCase, dispatcherProvider)

        var backClicked = false

        composeTestRule.setContent {
            DetailScreen(
                characterId = 1,
                viewModel = viewModel,
                onBackClick = { backClicked = true }
            )
        }

        composeTestRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()
        composeTestRule.onNodeWithText("Alive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Human").assertIsDisplayed()
        composeTestRule.onNodeWithText("Earth (C-137)").assertIsDisplayed()

        composeTestRule.onNodeWithTag("detail_back_button").performClick()
        assertTrue(backClicked)
    }
}
