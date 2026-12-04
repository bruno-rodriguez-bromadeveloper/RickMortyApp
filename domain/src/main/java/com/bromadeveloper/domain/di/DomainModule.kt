package com.bromadeveloper.domain.di

import com.bromadeveloper.domain.usecase.GetCharacterDetailUseCase
import com.bromadeveloper.domain.usecase.SearchCharactersUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module providing domain layer use cases ([SearchCharactersUseCase] and [GetCharacterDetailUseCase]).
 */
val domainModule: Module = module {
    factory { SearchCharactersUseCase(repository = get()) }
    factory { GetCharacterDetailUseCase(repository = get()) }
}
