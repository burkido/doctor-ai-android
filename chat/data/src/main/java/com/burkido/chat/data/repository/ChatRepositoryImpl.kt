package com.burkido.chat.data.repository

import com.burkido.chat.domain.ChatRepository
import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.entity.toExternalModel
import com.burkido.core.model.data.chat.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao,
    private val inboxDao: InboxDao,
) : ChatRepository {

    override fun getMessages(): Flow<List<Message>> {
        return messageDao.getAllMessages().map { messageEntities ->
            messageEntities.map { it.toExternalModel() }
        }
    }

    override suspend fun sendMessage(message: Message) {
        val messageEntity = MessageEntity(
            content = message.content,
            timestamp = message.timestamp,
            isSentByUser = message.isSentByUser,
            inboxItemId = 0 // Assuming a default value for inboxItemId
        )
        messageDao.insertMessage(messageEntity)
    }

    override suspend fun updateMessage(inboxId: Long, message: Message) {
        val messageEntity = MessageEntity(
            content = message.content,
            timestamp = message.timestamp,
            isSentByUser = message.isSentByUser,
            inboxItemId = inboxId // Assuming a default value for inboxItemId
        )
        messageDao.updateMessage(messageEntity)
    }

    override suspend fun deleteMessage(id: Long) {
        messageDao.deleteMessage(id)
    }

    override suspend fun deleteAllMessages(inboxId: Long) {
        inboxDao.deleteInbox(inboxId)
    }
}