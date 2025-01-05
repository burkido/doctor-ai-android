package com.burkido.chat.data.di

import com.burkido.chat.data.repository.ChatRepositoryImpl
import com.burkido.chat.domain.ChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatDataModule {

    @Binds
    internal abstract fun bindChatRepository(
        chatRepositoryImpl: ChatRepositoryImpl
    ): ChatRepository
}