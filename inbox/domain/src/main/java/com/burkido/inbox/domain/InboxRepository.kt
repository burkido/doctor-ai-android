package com.burkido.inbox.domain

import com.burkido.core.model.data.inbox.Inbox
import kotlinx.coroutines.flow.Flow

interface InboxRepository {

    fun getInboxItems(): Flow<List<Inbox>>

    suspend fun addInboxItem(inboxItem: Inbox)

    suspend fun updateLatestInboxMessage(inboxId: Long, message: String, timestamp: Long)

    suspend fun deleteInboxItem(id: Long)

    suspend fun deleteAllInboxItems()
}