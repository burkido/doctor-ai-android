package com.burkido.inbox.data.repository

import com.burkido.core.database.dao.InboxDao
import com.burkido.inbox.data.toEntity
import com.burkido.inbox.data.toInbox
import com.burkido.inbox.domain.Inbox
import com.burkido.inbox.domain.InboxRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InboxRepositoryImpl @Inject constructor(
    private val inboxDao: InboxDao
) : InboxRepository {

//    override fun getInboxStream(): Flow<List<Inbox>> {
//        return inboxDao
//            .getAllInboxItems()
//            .map { inboxEntities ->
//                inboxEntities.map { it.toInbox() }
//            }
//    }

    override fun getInboxStream(): Flow<List<Inbox>> {
    val fakeData = listOf(
        Inbox(id = 1, topicTitle = "Project Updates", chatTitle = "Team Chat", namespace = "work", lastMessage = "Latest project update", timestamp = 1737448374000, isFavorite = true),
        Inbox(id = 2, topicTitle = "Family", chatTitle = "Family Group", namespace = "personal", lastMessage = "Dinner plans", timestamp = 1737448372000, isFavorite = false),
        Inbox(id = 3, topicTitle = "Friends", chatTitle = "Friends Chat", namespace = "social", lastMessage = "Weekend trip", timestamp = 1627849923000, isFavorite = true),
        Inbox(id = 4, topicTitle = "AR/VR", chatTitle = "AR/VR Chat", namespace = "work", lastMessage = "New AR/VR project", timestamp = 1627849923000, isFavorite = false),
        Inbox(id = 5, topicTitle = "Health", chatTitle = "Health Chat", namespace = "personal", lastMessage = "Health tips", timestamp = 1627849923000, isFavorite = true),
        Inbox(id = 6, topicTitle = "Music", chatTitle = "Music Chat", namespace = "social", lastMessage = "New music album", timestamp = 1627849923000, isFavorite = false),
        Inbox(id = 7, topicTitle = "Movies", chatTitle = "Movies Chat", namespace = "social", lastMessage = "New movie release", timestamp = 1627849923000, isFavorite = true),
        Inbox(id = 8, topicTitle = "Books", chatTitle = "Books Chat", namespace = "social", lastMessage = "Book recommendations", timestamp = 1627849923000, isFavorite = false),
        Inbox(id = 9, topicTitle = "Travel", chatTitle = "Travel Chat", namespace = "social", lastMessage = "Travel plans", timestamp = 1627849923000, isFavorite = true),
    )
    return flowOf(fakeData)
}

    override suspend fun insertInboxItem(inbox: Inbox) {
        inboxDao.insertInbox(inbox.toEntity())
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