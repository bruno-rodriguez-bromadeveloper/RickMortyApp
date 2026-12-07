package com.bromadeveloper.rickmortyapp

import android.app.Application
import com.bromadeveloper.core.di.coreModule
import com.bromadeveloper.data.di.dataModule
import com.bromadeveloper.domain.di.domainModule
import com.bromadeveloper.presentation.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Custom [Application] class responsible for initializing Koin dependency injection.
 */
class RickAndMortyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@RickAndMortyApp)
            modules(
                listOf(
                    coreModule,
                    domainModule,
                    dataModule,
                    presentationModule
                )
            )
        }
    }
}
