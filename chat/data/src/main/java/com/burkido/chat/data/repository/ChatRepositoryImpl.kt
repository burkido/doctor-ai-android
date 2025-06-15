@file:OptIn(ExperimentalCoroutinesApi::class)

package com.burkido.chat.data.repository

import com.burkido.chat.data.toDomain
import com.burkido.chat.data.toEntity
import com.burkido.chat.data.toRequest
import com.burkido.chat.domain.AssistantAnswer
import com.burkido.chat.domain.ChatRepository
import com.burkido.chat.domain.HistoryItem
import com.burkido.chat.domain.Inbox
import com.burkido.chat.domain.Message
import com.burkido.chat.remote.ChatRequest
import com.burkido.chat.remote.RemoteChatDataSource
import com.burkido.core.database.LocalChatDataSource
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.map
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val localChatDataSource: LocalChatDataSource,
    private val remoteChatDataSource: RemoteChatDataSource,
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider
) : ChatRepository {

    override fun getMessagesStream(inboxId: Long): Flow<List<Message>> {
        return secureAuthDatastoreProvider.readValueStream()
            .map { it.userId } // Only map to userId to avoid unnecessary emissions
            .distinctUntilChanged() // Only emit when userId actually changes
            .flatMapLatest { userId ->
                localChatDataSource.getChatStream(inboxId, userId)
                    .map { messages -> messages.map { it.toDomain() } }
            }
    }
    
    override fun getInboxesStream(): Flow<List<Inbox>> {
        return secureAuthDatastoreProvider.readValueStream()
            .map { it.userId } // Only map to userId to avoid unnecessary emissions
            .distinctUntilChanged() // Only emit when userId actually changes
            .flatMapLatest { userId ->
                localChatDataSource.getInboxesByUserId(userId)
                    .map { inboxes -> inboxes.map { it.toDomain() } }
            }
    }

    override suspend fun insertMessage(
        inboxId: Long,
        message: Message
    ): Result<Long, DataError.Local> {
        return localChatDataSource.sendMessage(inboxId, message.toEntity(inboxId))
    }

    override suspend fun postMessage(
        history: List<HistoryItem>,
        message: String,
        title: String,
        namespace: String,
        language: String
    ): Result<AssistantAnswer, DataError.Network> {
        val request = ChatRequest(
            history = history.toRequest(),
            message = message,
            topic = title,
            namespace = namespace,
            assistantType = "doctor",
            language = language
        )
        return remoteChatDataSource
            .postMessage(request)
            .map { response ->
                secureAuthDatastoreProvider.setRemainingCredits(response.remainingCredit)
                response.toDomain()
            }
    }

    override suspend fun postAddCredit(amount: Int): EmptyDataResult<DataError.Network> {
        return remoteChatDataSource
            .postAddCredit(amount)
            .map { response -> secureAuthDatastoreProvider.setRemainingCredits(response.credit) }
    }

    override suspend fun deleteSelectedMessages(messageIds: List<Long>): EmptyDataResult<DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        return localChatDataSource.deleteSelectedMessages(messageIds, userId)
    }

    override suspend fun updateMessageFailure(messageId: Long, failed: Boolean) {
        val userId = secureAuthDatastoreProvider.readValue().userId
        localChatDataSource.updateFailure(messageId, failed, userId)
    }

    override suspend fun updateMessageRead(messageId: Long, isRead: Boolean) {
        val userId = secureAuthDatastoreProvider.readValue().userId
        localChatDataSource.updateMessageRead(messageId, isRead, userId)
    }

    override suspend fun updateMessageCreditSufficiency(messageId: Long, hasSufficientCredit: Boolean) {
        val userId = secureAuthDatastoreProvider.readValue().userId
        localChatDataSource.updateMessageCreditSufficiency(messageId, hasSufficientCredit, userId)
    }

    override suspend fun updateMessage(
        messageId: Long,
        content: String,
        timestamp: Long
    ): Result<Unit, DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        return localChatDataSource.updateMessage(messageId, content, timestamp, userId)
    }

    override suspend fun updateChatTitle(
        inboxId: Long,
        title: String
    ): EmptyDataResult<DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        return localChatDataSource.updateChatTitle(inboxId, title, userId)
    }

    override suspend fun generateInbox(inbox: Inbox): Result<Long, DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        val inboxWithUserId = inbox.toEntity(userId)
        return localChatDataSource.generateInbox(inboxWithUserId)
    }

    override suspend fun clearChat(inboxId: Long): EmptyDataResult<DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        return localChatDataSource.clearChat(inboxId, userId)
    }
    
    override suspend fun searchMessages(query: String, inboxId: Long): Result<List<Long>, DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        return localChatDataSource.searchMessageIdsByInbox(query, userId, inboxId)
    }
    
    override suspend fun countSearchResults(query: String, inboxId: Long): Result<Int, DataError.Local> {
        val userId = secureAuthDatastoreProvider.readValue().userId
        return localChatDataSource.countSearchResultsByInbox(query, userId, inboxId)
    }
}