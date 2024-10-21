package com.burkido.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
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


@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    fun provideDataStore(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(MedicineAIDispatchers.IO) ioDispatcher: CoroutineDispatcher,
        crypto: Crypto
    ): DataStore<AuthInfo> = DataStoreFactory.create(
        serializer = SecureSimpleDataSerializer(crypto),
        scope = CoroutineScope(scope.coroutineContext + ioDispatcher),

        ) {
        context.dataStoreFile("auth_info.pb")
    }

}