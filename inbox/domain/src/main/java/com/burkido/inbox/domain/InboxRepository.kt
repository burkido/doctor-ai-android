package com.burkido.inbox.domain

import kotlinx.coroutines.flow.Flow

interface InboxRepository {

    fun getInboxStream(): Flow<List<Inbox>>

    suspend fun insertInboxItem(inbox: Inbox): Long

    suspend fun updateChatTitle(inboxId: Long, chatTitle: String)

    suspend fun updateFavorite(inboxId: Long, isFavorite: Boolean)

    suspend fun deleteInboxItems(ids: List<Long>)

    suspend fun deleteAllInboxItems()
}