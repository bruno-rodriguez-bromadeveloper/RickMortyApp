package com.bromadeveloper.presentation.di

import com.bromadeveloper.presentation.detail.DetailViewModel
import com.bromadeveloper.presentation.search.SearchViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module providing presentation layer ViewModels.
 */
val presentationModule: Module = module {
    viewModel { SearchViewModel(searchCharactersUseCase = get(), dispatcherProvider = get()) }
    viewModel { DetailViewModel(getCharacterDetailUseCase = get(), dispatcherProvider = get()) }
}
