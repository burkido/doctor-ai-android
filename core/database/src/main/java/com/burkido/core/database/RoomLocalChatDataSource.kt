package com.burkido.core.database

import android.util.Log
import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.InboxMessageDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.model.ChatResource
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomLocalChatDataSource @Inject constructor(
    private val messageDao: MessageDao,
    private val inboxDao: InboxDao,
    private val inboxMessageDao: InboxMessageDao
) : LocalChatDataSource {

    override fun getChatStream(inboxId: Long): Flow<ChatResource> =
        inboxMessageDao.getChatResourceStream(inboxId)

    override suspend fun sendMessage(
        inboxId: Long,
        message: MessageEntity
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

    override suspend fun updateMessage(
        messageId: Long,
        content: String,
        timestamp: Long
    ): Result<Unit, DataError.Local> {
        return safeDbCallData {
            messageDao.updateMessage(messageId, content, timestamp)
        }
    }

    override suspend fun updateChatTitle(
        inboxId: Long,
        title: String
    ): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            inboxDao.updateChatTitle(inboxId, title)
        }
    }

    override suspend fun generateInbox(entity: InboxEntity): Result<Long, DataError.Local> {
        return safeDbCallData {
            val inboxEntity = InboxEntity(
                chatTitle = entity.chatTitle,
                topicTitle = entity.topicTitle,
                icon = 1
            )
            Log.d("RoomLocalChatDataSource", "[lastMessage bug] generateInbox: $inboxEntity")
            inboxDao.insertInbox(inboxEntity)
        }
    }

    override suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            inboxDao.deleteInbox(inboxId)
        }
    }
}