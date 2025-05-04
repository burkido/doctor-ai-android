@file:OptIn(ExperimentalCoroutinesApi::class)

package com.burkido.inbox.data.repository

import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.InboxMessageDao
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.inbox.data.toEntity
import com.burkido.inbox.data.toInbox
import com.burkido.inbox.domain.Inbox
import com.burkido.inbox.domain.InboxRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InboxRepositoryImpl @Inject constructor(
    private val inboxDao: InboxDao,
    private val inboxMessageDao: InboxMessageDao,
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider
) : InboxRepository {

    override fun getInboxStream(): Flow<List<Inbox>> {
        return secureAuthDatastoreProvider.readValueStream()
            .flatMapLatest { authInfo ->
                inboxMessageDao
                    .getInboxItemsWithLatestMessage(authInfo.userId)
                    .map { it.map { inboxResource -> inboxResource.toInbox() } }
            }
    }

    override suspend fun insertInboxItem(inbox: Inbox): Long {
        val userId = secureAuthDatastoreProvider.readValue().userId
        val inboxEntity = inbox.toEntity(userId)
        return inboxDao.insertInbox(inboxEntity)
    }

    override suspend fun updateChatTitle(inboxId: Long, chatTitle: String) {
        val userId = secureAuthDatastoreProvider.readValue().userId
        inboxDao.updateChatTitle(inboxId, chatTitle, userId)
    }

    override suspend fun updateFavorite(inboxId: Long, isFavorite: Boolean) {
        val userId = secureAuthDatastoreProvider.readValue().userId
        inboxDao.updateFavorite(inboxId, isFavorite, userId)
    }

    override suspend fun deleteInboxItems(ids: Set<Long>) {
        val userId = secureAuthDatastoreProvider.readValue().userId
        inboxDao.deleteInboxes(ids, userId)
    }

    override suspend fun deleteAllInboxItems() {
        val userId = secureAuthDatastoreProvider.readValue().userId
        inboxDao.deleteAllInboxItemsForUser(userId)
    }
}