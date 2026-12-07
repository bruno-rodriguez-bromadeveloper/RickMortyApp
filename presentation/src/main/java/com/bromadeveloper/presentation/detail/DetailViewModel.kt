package com.bromadeveloper.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.Resource
import com.bromadeveloper.domain.usecase.GetCharacterDetailUseCase
import com.bromadeveloper.presentation.detail.DetailContract.DetailEvent
import com.bromadeveloper.presentation.detail.DetailContract.DetailState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel managing the business logic and state for the Detail Screen following UDF/MVI.
 *
 * @property getCharacterDetailUseCase Use case for retrieving character detail.
 * @property dispatcherProvider Coroutine dispatcher provider for clean concurrency.
 */
class DetailViewModel(
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase,
    private val dispatcherProvider: CoroutineDispatcherProvider
) : ViewModel() {

    private val mutableState = MutableStateFlow(DetailState())

    /**
     * Public immutable state flow for the Detail Screen.
     */
    val state: StateFlow<DetailState> = mutableState.asStateFlow()

    /**
     * Processes incoming user events.
     *
     * @param event The [DetailEvent] to handle.
     */
    fun onEvent(event: DetailEvent) {
        when (event) {
            is DetailEvent.OnLoadDetail -> {
                loadCharacterDetail(event.characterId)
            }
        }
    }

    private fun loadCharacterDetail(characterId: Int) {
        viewModelScope.launch(dispatcherProvider.io) {
            mutableState.update { it.copy(isLoading = true, error = null) }
            when (val result = getCharacterDetailUseCase(characterId)) {
                is Resource.Success -> {
                    result.data.let { detail ->
                        withContext(dispatcherProvider.main) {
                            mutableState.update {
                                it.copy(
                                    isLoading = false,
                                    character = detail,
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
}
