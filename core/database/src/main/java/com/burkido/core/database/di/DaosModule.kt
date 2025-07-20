package com.burkido.core.database.di

import com.burkido.core.database.MedicineAIDatabase
import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.InboxMessageDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.dao.MessageFtsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object DaosModule {

    @Provides
    fun provideInboxDao(
        database: MedicineAIDatabase,
    ): InboxDao = database.inboxDao()

    @Provides
    fun provideInboxMessageDao(
        database: MedicineAIDatabase,
    ): InboxMessageDao = database.inboxMessageDao()

    @Provides
    fun provideMessageDao(
        database: MedicineAIDatabase,
    ): MessageDao = database.messageDao()

    @Provides
    fun provideMessageFtsDao(
        database: MedicineAIDatabase,
    ): MessageFtsDao = database.messageFtsDao()
}