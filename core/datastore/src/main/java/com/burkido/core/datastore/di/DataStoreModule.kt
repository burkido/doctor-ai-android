package com.burkido.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import com.burkido.core.common.dispatchers.Dispatcher
import com.burkido.core.common.dispatchers.MedicineAIDispatchers
import com.burkido.core.common.dispatchers.di.ApplicationScope
import com.burkido.core.datastore.security.Crypto
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.Serializable

@Serializable
data class AuthInfo(
    val accessToken: String,
    val refreshToken: String,
    val userId: String
)

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

//    fun provideDatastore(
//        crypto: Crypto,
//        @ApplicationContext context: Context,
//        @Dispatcher(MedicineAIDispatchers.IO) ioDispatcher: CoroutineDispatcher,
//        @ApplicationScope scope: CoroutineScope,
//    ): DataStore<AuthInfo> {
//
//    }
}