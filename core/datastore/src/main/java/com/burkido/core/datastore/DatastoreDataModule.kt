package com.burkido.core.datastore

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DatastoreDataModule {

    @Binds
    abstract fun bindDatastoreProvider(impl: DatastoreProviderImpl): DatastoreProvider

    @Binds
    abstract fun bindSecureDatastoreProvider(impl: SecureAuthDatastoreProviderImpl): SecureAuthDatastoreProvider

}