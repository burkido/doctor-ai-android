package com.burkido.core.database

import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import kotlinx.coroutines.flow.Flow

interface LocalChatDataSource {

    fun getChatStream(inboxId: Long, userId: String): Flow<List<MessageEntity>>

    fun getInboxesByUserId(userId: String): Flow<List<InboxEntity>>

    suspend fun sendMessage(inboxId: Long, message: MessageEntity): Result<Long, DataError.Local>

    suspend fun deleteSelectedMessages(messageIds: List<Long>, userId: String): EmptyDataResult<DataError.Local>

    suspend fun updateFailure(messageId: Long, failed: Boolean, userId: String)

    suspend fun updateMessageRead(messageId: Long, isRead: Boolean, userId: String)

    suspend fun updateMessageCreditSufficiency(
        messageId: Long,
        hasSufficientCredit: Boolean,
        userId: String
    )

    suspend fun updateMessage(
        messageId: Long,
        content: String,
        timestamp: Long,
        userId: String
    ): Result<Unit, DataError.Local>

    suspend fun updateChatTitle(inboxId: Long, title: String, userId: String): EmptyDataResult<DataError.Local>

    suspend fun generateInbox(entity: InboxEntity): Result<Long, DataError.Local>

    suspend fun clearChat(inboxId: Long, userId: String): EmptyDataResult<DataError.Local>
    
    suspend fun searchMessageIdsByInbox(query: String, userId: String, inboxId: Long): Result<List<Long>, DataError.Local>
    
    suspend fun countSearchResultsByInbox(query: String, userId: String, inboxId: Long): Result<Int, DataError.Local>
    
    suspend fun getMessagesByIds(messageIds: List<Long>): List<MessageEntity>
}