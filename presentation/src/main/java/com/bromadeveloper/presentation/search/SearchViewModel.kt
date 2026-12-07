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
    private var pagingJob: Job? = null

    /**
     * Processes incoming user events.
     *
     * @param event The [SearchEvent] to handle.
     */
    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.OnQueryChanged -> {
                mutableState.update { it.copy(query = event.query, error = null, currentPage = 1, hasNextPage = false) }
                performSearch(event.query)
            }
            is SearchEvent.OnLoadMore -> {
                loadNextPage()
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
        pagingJob?.cancel()

        if (query.isBlank()) {
            mutableState.update {
                it.copy(
                    isLoading = false,
                    isPagingLoading = false,
                    characters = emptyList(),
                    error = null,
                    currentPage = 1,
                    hasNextPage = false
                )
            }
            return
        }

        searchJob = viewModelScope.launch(dispatcherProvider.io) {
            mutableState.update { it.copy(isLoading = true, error = null) }
            when (val result = searchCharactersUseCase(query, 1)) {
                is Resource.Success -> {
                    result.data.let { page ->
                        withContext(dispatcherProvider.main) {
                            mutableState.update {
                                it.copy(
                                    isLoading = false,
                                    characters = page.results,
                                    currentPage = 1,
                                    hasNextPage = page.hasNextPage,
                                    error = null
                                )
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    result.throwable.localizedMessage?.let { msg ->
                        withContext(dispatcherProvider.main) {
                            mutableState.update { it.copy(isLoading = false, error = msg) }
                        }
                    } ?: withContext(dispatcherProvider.main) {
                        mutableState.update { it.copy(isLoading = false, error = "Unknown error occurred") }
                    }
                }
            }
        }
    }

    private fun loadNextPage() {
        val currentState = mutableState.value
        if (currentState.isLoading || currentState.isPagingLoading || !currentState.hasNextPage) {
            return
        }

        pagingJob = viewModelScope.launch(dispatcherProvider.io) {
            mutableState.update { it.copy(isPagingLoading = true) }
            val nextPage = currentState.currentPage + 1
            when (val result = searchCharactersUseCase(currentState.query, nextPage)) {
                is Resource.Success -> {
                    result.data.let { page ->
                        withContext(dispatcherProvider.main) {
                            mutableState.update {
                                it.copy(
                                    isPagingLoading = false,
                                    characters = it.characters + page.results,
                                    currentPage = nextPage,
                                    hasNextPage = page.hasNextPage
                                )
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    withContext(dispatcherProvider.main) {
                        mutableState.update { it.copy(isPagingLoading = false) }
                    }
                }
            }
        }
    }
}
