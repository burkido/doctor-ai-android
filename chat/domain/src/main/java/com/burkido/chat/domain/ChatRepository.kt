package com.burkido.chat.domain

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun getMessagesStream(inboxId: Long): Flow<List<Message>>
    
    fun getInboxesStream(): Flow<List<Inbox>>

    suspend fun insertMessage(
        inboxId: Long,
        message: Message
    ): Result<Long, DataError.Local>

    suspend fun postMessage(
        history: List<HistoryItem>,
        message: String,
        title: String,
        namespace: String,
        language: String
    ): Result<AssistantAnswer, DataError.Network>

    suspend fun postAddCredit(
        amount: Int
    ): EmptyDataResult<DataError.Network>

    suspend fun deleteSelectedMessages(messageIds: List<Long>): EmptyDataResult<DataError.Local>

    suspend fun updateMessageFailure(messageId: Long, failed: Boolean)

    suspend fun updateMessageRead(messageId: Long, isRead: Boolean)

    suspend fun updateMessageCreditSufficiency(messageId: Long, hasSufficientCredit: Boolean)

    suspend fun updateMessage(
        messageId: Long,
        content: String,
        timestamp: Long
    ): Result<Unit, DataError.Local>

    suspend fun updateChatTitle(inboxId: Long, title: String): EmptyDataResult<DataError.Local>

    suspend fun generateInbox(inbox: Inbox): Result<Long, DataError.Local>

    suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local>
    
    suspend fun searchMessages(query: String, inboxId: Long): Result<List<Long>, DataError.Local>
    
    suspend fun countSearchResults(query: String, inboxId: Long): Result<Int, DataError.Local>
}