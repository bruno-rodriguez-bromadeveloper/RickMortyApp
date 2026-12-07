package com.bromadeveloper.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.usecase.SearchCharactersUseCase
import com.bromadeveloper.presentation.search.SearchContract.SearchEffect
import com.bromadeveloper.presentation.search.SearchContract.SearchEvent
import com.bromadeveloper.presentation.search.SearchContract.SearchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel managing the business logic and state for the Search Screen following UDF/MVI.
 *
 * @property searchCharactersUseCase Use case for searching characters.
 * @property dispatcherProvider Coroutine dispatcher provider for clean concurrency.
 */
class SearchViewModel(
    private val searchCharactersUseCase: SearchCharactersUseCase,
    private val dispatcherProvider: CoroutineDispatcherProvider
) : ViewModel() {

    private val mutableState = MutableStateFlow(SearchState())

    /**
     * Public immutable state flow for the Search Screen.
     */
    val state: StateFlow<SearchState> = mutableState.asStateFlow()

    private val effectChannel = Channel<SearchEffect>()

    /**
     * Public flow for one-time side effects.
     */
    val effect = effectChannel.receiveAsFlow()

    private var searchJob: Job? = null

    /**
     * Processes incoming user events.
     *
     * @param event The [SearchEvent] to handle.
     */
    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.OnQueryChanged -> {
                mutableState.update { it.copy(query = event.query, error = null) }
                performSearch(event.query)
            }
            is SearchEvent.OnCharacterClicked -> {
                viewModelScope.launch {
                    effectChannel.send(SearchEffect.NavigateToDetail(event.characterId))
                }
            }
        }
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            mutableState.update { it.copy(isLoading = false, characters = emptyList(), error = null) }
            return
        }

        searchJob = viewModelScope.launch(dispatcherProvider.io) {
            mutableState.update { it.copy(isLoading = true, error = null) }
            when (val result = searchCharactersUseCase(query, 1)) {
                is Resource.Success -> {
                    val page = result.data
                    withContext(dispatcherProvider.main) {
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                characters = page.results,
                                error = null
                            )
                        }
                    }
                }
                is Resource.Error -> {
                    withContext(dispatcherProvider.main) {
                        mutableState.update {
                            it.copy(
                                isLoading = false,
                                error = result.throwable.localizedMessage ?: "Unknown error occurred"
                            )
                        }
                    }
                }
            }
        }
    }
}
