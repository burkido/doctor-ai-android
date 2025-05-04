package com.burkido.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.burkido.core.common.dispatchers.Dispatcher
import com.burkido.core.common.dispatchers.MedicineAIDispatchers
import com.burkido.core.common.dispatchers.di.ApplicationScope
import com.burkido.core.datastore.AdInfo
import com.burkido.core.datastore.AdList
import com.burkido.core.datastore.AuthInfo
import com.burkido.core.datastore.SecureAdDataStoreProvider
import com.burkido.core.datastore.SecureAdDataStoreProviderImpl
import com.burkido.core.datastore.serializer.SecureAdListSerializer
import com.burkido.core.datastore.serializer.SecureAuthDataSerializer
import com.burkido.core.datastore.security.Crypto
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatastoreModule {

    @Singleton
    @Provides
    fun provideSecureAuthDataStoreProto(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(MedicineAIDispatchers.IO) ioDispatcher: CoroutineDispatcher,
        crypto: Crypto
    ): DataStore<AuthInfo> = DataStoreFactory.create(
        serializer = SecureAuthDataSerializer(crypto),
        scope = CoroutineScope(scope.coroutineContext + ioDispatcher),
        produceFile = { context.dataStoreFile("auth_info.pb") },
    )

    @Singleton
    @Provides
    fun provideSecureAdListDataStore(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(MedicineAIDispatchers.IO) ioDispatcher: CoroutineDispatcher,
        crypto: Crypto
    ): DataStore<AdList> = DataStoreFactory.create(
        serializer = SecureAdListSerializer(crypto),
        scope = CoroutineScope(scope.coroutineContext + ioDispatcher),
        produceFile = { context.dataStoreFile("ad_list.pb") },
    )
    
    @Singleton
    @Provides
    fun provideSecureAdDataStoreProvider(
        dataStore: DataStore<AdList>
    ): SecureAdDataStoreProvider = SecureAdDataStoreProviderImpl(dataStore)

    @Singleton
    @Provides
    fun provideDataStorePreferences(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(MedicineAIDispatchers.IO) ioDispatcher: CoroutineDispatcher
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler(
            produceNewData = { emptyPreferences() }
        ),
        scope = CoroutineScope(scope.coroutineContext + ioDispatcher),
        produceFile = { context.preferencesDataStoreFile("user_preferences.pb") }
    )
}