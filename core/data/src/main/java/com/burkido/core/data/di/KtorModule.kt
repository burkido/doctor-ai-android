package com.burkido.core.data.di

import com.burkido.core.domain.SessionStorage
import com.burkido.core.network.HttpClientFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Singleton
    @Provides
    fun provideHttpClientFactory(
        sessionStorage: SessionStorage,
        //authenticationManager: AuthenticationManager
    ): HttpClientFactory {
        return HttpClientFactory(sessionStorage/*authenticationManager*/)
    }

    @Singleton
    @Provides
    fun provideHttpClient(httpClientFactory: HttpClientFactory): HttpClient {
        return httpClientFactory.build()
    }
}