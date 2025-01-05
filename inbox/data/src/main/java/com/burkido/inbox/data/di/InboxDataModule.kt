package com.burkido.inbox.data.di

import com.burkido.inbox.data.repository.InboxRepositoryImpl
import com.burkido.inbox.domain.InboxRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class InboxDataModule {

    @Binds
    internal abstract fun bindInboxRepository(
        inboxRepositoryImpl: InboxRepositoryImpl
    ): InboxRepository
}