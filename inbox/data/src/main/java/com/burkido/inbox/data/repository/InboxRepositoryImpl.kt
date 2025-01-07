package com.burkido.inbox.data.repository

import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.toExternalModel
import com.burkido.core.model.data.inbox.Inbox
import com.burkido.inbox.domain.InboxRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InboxRepositoryImpl @Inject constructor(
    private val inboxDao: InboxDao
) : InboxRepository {

    override fun getInboxItems(): Flow<List<Inbox>> {
        return inboxDao.getAllInboxItems().map { inboxEntities ->
            inboxEntities.map { it.toExternalModel() }
        }
    }

    override suspend fun addInboxItem(inboxItem: Inbox) {
        val inboxEntity = InboxEntity(
            chatTitle = inboxItem.chatTitle,
            topicTitle = inboxItem.topicTitle,
            icon = 0, // Assuming a default value for icon
            timestamp = inboxItem.timestamp,
            lastMessage = inboxItem.lastMessage,
            namespace = inboxItem.namespace
        )
        inboxDao.insertInbox(inboxEntity)
    }

    override suspend fun updateLatestInboxMessage(inboxId: Long, message: String, timestamp: Long) {
        inboxDao.updateLastMessage(inboxId, message, timestamp)
    }

    override suspend fun updateChatTitle(inboxId: Long, chatTitle: String) {
        inboxDao.updateChatTitle(inboxId, chatTitle)
    }

    override suspend fun deleteInboxItem(id: Long) {
        inboxDao.deleteInbox(id)
    }

    override suspend fun deleteAllInboxItems() {
        inboxDao.deleteAllInboxItems()
    }
}