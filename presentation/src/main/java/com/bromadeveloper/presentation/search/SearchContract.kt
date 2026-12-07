package com.bromadeveloper.presentation.search

import com.bromadeveloper.domain.model.CharacterSummary

/**
 * MVI Contract for the Search Screen containing State, Event, and Effect definitions.
 */
object SearchContract {

    /**
     * Immutable UI state for the Search Screen.
     *
     * @property query Current search query text.
     * @property isLoading Indicates whether initial search loading is in progress.
     * @property isPagingLoading Indicates whether loading subsequent pages is in progress.
     * @property characters List of loaded character summaries.
     * @property currentPage Current pagination page index.
     * @property hasNextPage Indicates whether more pages are available.
     * @property error Error message if any operation failed.
     */
    data class SearchState(
        val query: String = "",
        val isLoading: Boolean = false,
        val isPagingLoading: Boolean = false,
        val characters: List<CharacterSummary> = emptyList(),
        val currentPage: Int = 1,
        val hasNextPage: Boolean = false,
        val error: String? = null
    )

    /**
     * User actions / intents for the Search Screen.
     */
    sealed interface SearchEvent {
        /**
         * Triggered when the user types or modifies the search query.
         */
        data class OnQueryChanged(val query: String) : SearchEvent

        /**
         * Triggered when the user scrolls near the end of the list to load more items.
         */
        data object OnLoadMore : SearchEvent

        /**
         * Triggered when the user clicks on a character item.
         */
        data class OnCharacterClicked(val characterId: Int) : SearchEvent
    }

    /**
     * One-time side effects emitted by the Search ViewModel.
     */
    sealed interface SearchEffect {
        /**
         * Requests navigation to the detail screen for the given [characterId].
         */
        data class NavigateToDetail(val characterId: Int) : SearchEffect
    }
}
