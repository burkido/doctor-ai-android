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
import com.burkido.core.datastore.security.Crypto
import com.burkido.core.datastore.serializer.SecureSimpleDataSerializer
import com.medicineai.core.datastoreproto.AuthInfoOuterClass.AuthInfo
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
    fun provideSecureDataStoreProto(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(MedicineAIDispatchers.IO) ioDispatcher: CoroutineDispatcher,
        crypto: Crypto
    ): DataStore<AuthInfo> = DataStoreFactory.create(
        serializer = SecureSimpleDataSerializer(crypto),
        scope = CoroutineScope(scope.coroutineContext + ioDispatcher),
        produceFile = { context.dataStoreFile("auth_info.pb") },
    )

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