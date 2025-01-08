package com.burkido.chat.domain

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.model.data.chat.ChatResponse
import com.burkido.core.model.data.chat.HistoryItem
import com.burkido.core.model.data.chat.Message
import com.burkido.core.model.data.inbox.Inbox
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun getMessages(): Flow<List<Message>>

    suspend fun insertMessage(inboxId: Long, message: Message): Result<Long, DataError.Local>

    suspend fun postMessage(
        history: List<HistoryItem>,
        message: String,
        namespace: String
    ): Result<ChatResponse, DataError.Network>

    suspend fun deleteMessage(id: Long): EmptyDataResult<DataError.Local>

    suspend fun deleteSelectedMessages(messageIds: List<Long>): EmptyDataResult<DataError.Local>

    suspend fun updateMessageFailure(messageId: Long, failed: Boolean)

    suspend fun updateMessageRead(messageId: Long, isRead: Boolean)

    suspend fun generateInbox(inbox: Inbox): EmptyDataResult<DataError.Local>

    suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local>

}