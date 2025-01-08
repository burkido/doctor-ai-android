package com.burkido.chat.data.di

import com.burkido.chat.data.datasource.KtorRemoteChatDataSource
import com.burkido.chat.data.datasource.RoomLocalChatDataSource
import com.burkido.chat.data.repository.ChatRepositoryImpl
import com.burkido.chat.domain.ChatRepository
import com.burkido.chat.domain.LocalChatDataSource
import com.burkido.chat.domain.RemoteChatDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatDataModule {

    @Binds
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds
    abstract fun bindLocalChatDataSource(dataSource: RoomLocalChatDataSource): LocalChatDataSource

    @Binds
    abstract fun bindRemoteChatDataSource(dataSource: KtorRemoteChatDataSource): RemoteChatDataSource
}