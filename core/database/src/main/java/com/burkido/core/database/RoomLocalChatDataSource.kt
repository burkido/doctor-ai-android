package com.burkido.core.database

import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.dao.MessageFtsDao
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomLocalChatDataSource @Inject constructor(
    private val messageDao: MessageDao,
    private val inboxDao: InboxDao,
    private val messageFtsDao: MessageFtsDao
) : LocalChatDataSource {

    override fun getChatStream(inboxId: Long, userId: String): Flow<List<MessageEntity>> =
        messageDao.getMessagesByInboxId(inboxId, userId)

    override fun getInboxesByUserId(userId: String): Flow<List<InboxEntity>> =
        inboxDao.getInboxesByUserId(userId)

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
                    icon = message.icon,
                    inboxId = inboxId,
                    failed = message.failed,
                    hasSufficientCredit = message.hasSufficientCredit,
                    sourcesJson = message.sourcesJson
                )
            )
        }
    }

    override suspend fun deleteSelectedMessages(messageIds: List<Long>, userId: String): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            messageDao.deleteSelectedMessages(messageIds, userId)
        }
    }

    override suspend fun updateFailure(messageId: Long, failed: Boolean, userId: String) {
        messageDao.updateMessageFailure(messageId, failed, userId)
    }

    override suspend fun updateMessageRead(messageId: Long, isRead: Boolean, userId: String) {
        messageDao.updateMessageRead(messageId, isRead, userId)
    }

    override suspend fun updateMessageCreditSufficiency(messageId: Long, hasSufficientCredit: Boolean, userId: String) {
        messageDao.updateMessageCreditSufficiency(messageId, hasSufficientCredit, userId)
    }

    override suspend fun updateMessage(
        messageId: Long,
        content: String,
        timestamp: Long,
        userId: String
    ): Result<Unit, DataError.Local> {
        return safeDbCallData {
            messageDao.updateMessage(messageId, content, timestamp, userId)
        }
    }

    override suspend fun updateChatTitle(
        inboxId: Long,
        title: String,
        userId: String
    ): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            inboxDao.updateChatTitle(inboxId, title, userId)
        }
    }

    override suspend fun generateInbox(entity: InboxEntity): Result<Long, DataError.Local> {
        return safeDbCallData {
            inboxDao.insertInbox(entity)
        }
    }

    override suspend fun clearChat(inboxId: Long, userId: String): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            inboxDao.deleteInbox(inboxId, userId)
        }
    }
    
    override suspend fun countSearchResultsByInbox(query: String, userId: String, inboxId: Long): Result<Int, DataError.Local> {
        return safeDbCallData {
            messageFtsDao.countSearchMessagesByInbox("*$query*", userId, inboxId)
        }
    }

    override suspend fun searchMessageIdsByInbox(query: String, userId: String, inboxId: Long): Result<List<Long>, DataError.Local> {
        return safeDbCallData {
            messageFtsDao.searchMessagesByInbox("*$query*", userId, inboxId)
        }
    }
    
    override suspend fun getMessagesByIds(messageIds: List<Long>): List<MessageEntity> {
        return messageDao.getMessagesByIds(messageIds)
    }
}