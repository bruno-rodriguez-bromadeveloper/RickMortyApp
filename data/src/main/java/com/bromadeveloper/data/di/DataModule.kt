package com.bromadeveloper.data.di

import com.bromadeveloper.core.Constants
import com.bromadeveloper.data.local.CharacterCache
import com.bromadeveloper.data.remote.RickAndMortyApiService
import com.bromadeveloper.data.repository.CharacterRepositoryImpl
import com.bromadeveloper.domain.repository.CharacterRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.module.Module
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Koin module providing data layer dependencies (OkHttpClient, Retrofit, ApiService, CharacterCache, and CharacterRepository).
 */
val dataModule: Module = module {
    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    single {
        OkHttpClient.Builder().apply {
            addInterceptor(get<HttpLoggingInterceptor>())
            connectTimeout(Constants.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            readTimeout(Constants.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            writeTimeout(Constants.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        }.build()
    }

    single {
        Retrofit.Builder().apply {
            baseUrl(Constants.BASE_URL)
            client(get<OkHttpClient>())
            addConverterFactory(GsonConverterFactory.create())
        }.build()
    }

    single<RickAndMortyApiService> {
        get<Retrofit>().create(RickAndMortyApiService::class.java)
    }

    single {
        CharacterCache(timeProvider = get())
    }

    single<CharacterRepository> {
        CharacterRepositoryImpl(apiService = get(), cache = get())
    }
}
