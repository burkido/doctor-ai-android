package com.burkido.chat.remote

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteChatModule {

    @Binds
    abstract fun bindRemoteChatDataSource(dataSource: KtorRemoteChatDataSource): RemoteChatDataSource
}