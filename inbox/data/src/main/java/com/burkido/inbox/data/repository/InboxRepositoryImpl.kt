package com.burkido.inbox.data.repository

import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.InboxMessageDao
import com.burkido.inbox.data.toEntity
import com.burkido.inbox.data.toInbox
import com.burkido.inbox.domain.Inbox
import com.burkido.inbox.domain.InboxRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InboxRepositoryImpl @Inject constructor(
    private val inboxDao: InboxDao,
    private val inboxMessageDao: InboxMessageDao
) : InboxRepository {

    override fun getInboxStream(): Flow<List<Inbox>> {
        return inboxMessageDao
            .getInboxItemsWithLatestMessage()
            .map { it.map { inboxResource -> inboxResource.toInbox() } }
    }

    override suspend fun insertInboxItem(inbox: Inbox): Long {
        return inboxDao.insertInbox(inbox.toEntity())
    }

    override suspend fun updateChatTitle(inboxId: Long, chatTitle: String) {
        inboxDao.updateChatTitle(inboxId, chatTitle)
    }

    override suspend fun updateFavorite(inboxId: Long, isFavorite: Boolean) {
        inboxDao.updateFavorite(inboxId, isFavorite)
    }

    override suspend fun deleteInboxItems(ids: List<Long>) {
        inboxDao.deleteInboxes(ids)
    }

    override suspend fun deleteAllInboxItems() {
        inboxDao.deleteAllInboxItems()
    }
}