package com.bromadeveloper.rickmortyapp.di

import com.bromadeveloper.core.di.coreModule
import com.bromadeveloper.data.di.dataModule
import com.bromadeveloper.domain.di.domainModule
import com.bromadeveloper.presentation.di.presentationModule
import org.junit.jupiter.api.Test
import org.koin.test.KoinTest
import org.koin.test.check.checkModules

/**
 * Koin module verification test ensuring full dependency graph integrity across all modules.
 */
class KoinModuleTest : KoinTest {

    @Test
    fun verifyKoinGraph() {
        checkModules {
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
