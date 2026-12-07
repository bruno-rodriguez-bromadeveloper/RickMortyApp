package com.bromadeveloper.presentation.detail

import com.bromadeveloper.domain.model.CharacterDetail

/**
 * MVI Contract for the Detail Screen containing State and Event definitions.
 */
object DetailContract {

    /**
     * Immutable UI state for the Detail Screen.
     *
     * @property isLoading Indicates whether character detail loading is in progress.
     * @property character Detailed character data if successfully loaded.
     * @property error Error message if loading failed.
     */
    data class DetailState(
        val isLoading: Boolean = false,
        val character: CharacterDetail? = null,
        val error: String? = null
    )

    /**
     * User actions / intents for the Detail Screen.
     */
    sealed interface DetailEvent {
        /**
         * Triggered to load character detail for the given [characterId].
         */
        data class OnLoadDetail(val characterId: Int) : DetailEvent
    }
}
