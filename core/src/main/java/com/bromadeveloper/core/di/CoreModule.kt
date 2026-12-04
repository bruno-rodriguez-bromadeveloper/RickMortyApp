package com.bromadeveloper.core.di

import com.bromadeveloper.core.util.CoroutineDispatcherProvider
import com.bromadeveloper.core.util.DefaultCoroutineDispatcherProvider
import com.bromadeveloper.core.util.SystemTimeProvider
import com.bromadeveloper.core.util.TimeProvider
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module providing core technical singletons such as [TimeProvider] and [CoroutineDispatcherProvider].
 */
val coreModule: Module = module {
    single<TimeProvider> { SystemTimeProvider() }
    single<CoroutineDispatcherProvider> { DefaultCoroutineDispatcherProvider() }
}
