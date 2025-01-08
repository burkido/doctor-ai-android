package com.burkido.chat.data.repository

import com.burkido.chat.data.datasource.KtorRemoteChatDataSource
import com.burkido.chat.domain.ChatRepository
import com.burkido.chat.domain.LocalChatDataSource
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.model.data.chat.ChatResponse
import com.burkido.core.model.data.chat.HistoryItem
import com.burkido.core.model.data.chat.Message
import com.burkido.core.model.data.inbox.Inbox
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val localChatDataSource: LocalChatDataSource,
    private val remoteChatDataSource: KtorRemoteChatDataSource
) : ChatRepository {

    override fun getMessages(): Flow<List<Message>> {
        return localChatDataSource.getMessages()
    }

    override suspend fun insertMessage(
        inboxId: Long,
        message: Message
    ): Result<Long, DataError.Local> {
        return localChatDataSource.sendMessage(inboxId, message)
    }

    override suspend fun postMessage(
        history: List<HistoryItem>,
        message: String,
        namespace: String
    ): Result<ChatResponse, DataError.Network> {
        return remoteChatDataSource.postMessage(history, message, namespace)
    }

    override suspend fun deleteMessage(id: Long): EmptyDataResult<DataError.Local> {
        return localChatDataSource.deleteMessage(id)
    }

    override suspend fun deleteSelectedMessages(messageIds: List<Long>): EmptyDataResult<DataError.Local> {
        return localChatDataSource.deleteSelectedMessages(messageIds)
    }

    override suspend fun updateMessageFailure(messageId: Long, failed: Boolean) {
        localChatDataSource.updateFailure(messageId, failed)
    }

    override suspend fun updateMessageRead(messageId: Long, isRead: Boolean) {
        localChatDataSource.updateMessageRead(messageId, isRead)
    }

    override suspend fun generateInbox(inbox: Inbox): EmptyDataResult<DataError.Local> {
        return localChatDataSource.generateInbox(inbox)
    }

    override suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local> {
        return localChatDataSource.clearChat(inboxId)
    }
}