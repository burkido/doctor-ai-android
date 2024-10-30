package com.burkido.core.data.di

import com.burkido.core.data.session.DatastoreSessionStorage
import com.burkido.core.data.userpreferences.DatastoreUserPreferences
import com.burkido.core.domain.SessionStorage
import com.burkido.core.domain.UserPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreDataModule {

    @Binds
    abstract fun bindSessionStorage(impl: DatastoreSessionStorage): SessionStorage

    @Binds
    abstract fun bindUserPreferences(impl: DatastoreUserPreferences): UserPreferences

}