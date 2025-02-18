package com.burkido.core.data.di

import com.burkido.core.data.userpreferences.DatastoreUserPreferences
import com.burkido.core.domain.UserPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreDataModule {

    @Binds
    abstract fun bindUserPreferences(impl: DatastoreUserPreferences): UserPreferences

}