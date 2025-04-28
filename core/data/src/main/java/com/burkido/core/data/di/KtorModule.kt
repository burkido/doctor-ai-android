package com.burkido.core.data.di

import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.datastore.SecureDatastoreProvider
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
        secureDatastoreProvider: SecureDatastoreProvider,
        datastoreProvider: DatastoreProvider
    ): HttpClientFactory {
        return HttpClientFactory(secureDatastoreProvider, datastoreProvider)
    }

    @Singleton
    @Provides
    fun provideHttpClient(httpClientFactory: HttpClientFactory): HttpClient {
        return httpClientFactory.build()
    }
}