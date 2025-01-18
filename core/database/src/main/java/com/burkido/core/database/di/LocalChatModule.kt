package com.burkido.core.database.di

import com.burkido.core.database.LocalChatDataSource
import com.burkido.core.database.RoomLocalChatDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LocalChatModule {

    @Binds
    abstract fun bindLocalChatDataSource(dataSource: RoomLocalChatDataSource): LocalChatDataSource
}