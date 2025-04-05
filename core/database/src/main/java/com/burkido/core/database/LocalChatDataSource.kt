package com.burkido.core.database

import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.model.ChatResource
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import kotlinx.coroutines.flow.Flow

interface LocalChatDataSource {

    fun getChatStream(inboxId: Long): Flow<List<MessageEntity>>

    suspend fun sendMessage(inboxId: Long, message: MessageEntity): Result<Long, DataError.Local>

    suspend fun deleteSelectedMessages(messageIds: List<Long>): EmptyDataResult<DataError.Local>

    suspend fun updateFailure(messageId: Long, failed: Boolean)

    suspend fun updateMessageRead(messageId: Long, isRead: Boolean)

    suspend fun updateMessage(
        messageId: Long,
        content: String,
        timestamp: Long
    ): Result<Unit, DataError.Local>

    suspend fun updateChatTitle(inboxId: Long, title: String): EmptyDataResult<DataError.Local>

    suspend fun generateInbox(entity: InboxEntity): Result<Long, DataError.Local>

    suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local>
}