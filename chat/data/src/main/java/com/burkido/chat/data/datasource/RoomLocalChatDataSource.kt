package com.burkido.chat.data.datasource

import com.burkido.chat.domain.LocalChatDataSource
import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.entity.toExternalModel
import com.burkido.core.database.safeDbCall
import com.burkido.core.database.safeDbCallData
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.model.data.chat.Message
import com.burkido.core.model.data.inbox.Inbox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomLocalChatDataSource @Inject constructor(
    private val messageDao: MessageDao,
    private val inboxDao: InboxDao
) : LocalChatDataSource {

    override fun getMessages(): Flow<List<Message>> {
        return messageDao.getAllMessages().map { messageEntities ->
            messageEntities.map { it.toExternalModel() }
        }
    }

    override suspend fun sendMessage(
        inboxId: Long,
        message: Message
    ): Result<Long, DataError.Local> {
        return safeDbCallData {
            messageDao.insertMessage(
                MessageEntity(
                    content = message.content,
                    timestamp = message.timestamp,
                    role = message.role,
                    inboxId = inboxId,
                    failed = message.failed
                )
            )
        }
    }

    override suspend fun deleteMessage(id: Long): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            messageDao.deleteMessage(id)
        }
    }

    override suspend fun deleteSelectedMessages(messageIds: List<Long>): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            messageDao.deleteSelectedMessages(messageIds)
        }
    }

    override suspend fun updateFailure(messageId: Long, failed: Boolean) {
        messageDao.updateMessageFailure(messageId, failed)
    }

    override suspend fun updateMessageRead(messageId: Long, isRead: Boolean) {
        messageDao.updateMessageRead(messageId, isRead)
    }

    override suspend fun generateInbox(inbox: Inbox): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            val inboxEntity = InboxEntity(
                chatTitle = inbox.chatTitle,
                topicTitle = inbox.topicTitle,
                namespace = inbox.namespace,
                icon = 1,
                timestamp = inbox.timestamp,
                lastMessage = inbox.lastMessage,
            )
            inboxDao.insertInbox(inboxEntity)
        }
    }

    override suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            inboxDao.deleteInbox(inboxId)
        }
    }
}