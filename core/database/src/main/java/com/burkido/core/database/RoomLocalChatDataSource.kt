package com.burkido.core.database

import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class RoomLocalChatDataSource @Inject constructor(
    private val messageDao: MessageDao,
    private val inboxDao: InboxDao
) : LocalChatDataSource {

//    override fun getMessages(): Flow<List<Message>> {
//        return messageDao.getAllMessages().map { messageEntities ->
//            messageEntities.map { it.toExternalModel() }
//        }
//    }

    override fun getMessages(): Flow<List<MessageEntity>> {
        val sampleMessages = listOf(
            MessageEntity(
                inboxId = 1,
                content = "Hello!",
                timestamp = 1633036800000,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "Hi there! How can I help you today?",
                timestamp = 1633036860001,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "I need some information about your services.",
                timestamp = 1633036920002,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = 1633036980003,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            MessageEntity(
                inboxId = 1,
                content = "I need some information about your services.",
                timestamp = System.currentTimeMillis() - 5,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = System.currentTimeMillis() - 4,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            MessageEntity(
                inboxId = 1,
                content = "Thanks",
                timestamp = System.currentTimeMillis() - 3,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "You're welcome! If you have any other questions, feel free to ask.",
                timestamp = System.currentTimeMillis() - 2,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "What should I do if I have an emergency? The story is that I have a severe headache and I don't know what to do. It's been going on for a few hours now.",
                timestamp = System.currentTimeMillis() - 1,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageEntity(
                inboxId = 1,
                content = "I'm sorry to hear that. If you're experiencing a severe headache that's been going on for a few hours, it's important to seek medical attention immediately. You can call emergency services or go to the nearest hospital for help. It's better to be safe than sorry. I hope you feel better soon.",
                timestamp = System.currentTimeMillis(),
                role = "assistant",
                failed = false,
                isRead = false
            )
        )
        return flowOf(sampleMessages)
    }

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

    override suspend fun updateChatTitle(
        inboxId: Long,
        title: String
    ): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            inboxDao.updateChatTitle(inboxId, title)
        }
    }

    override suspend fun generateInbox(entity: InboxEntity): EmptyDataResult<DataError.Local> {
        return safeDbCall {
            val inboxEntity = InboxEntity(
                chatTitle = entity.chatTitle,
                topicTitle = entity.topicTitle,
                namespace = entity.namespace,
                icon = 1,
                timestamp = entity.timestamp,
                lastMessage = entity.lastMessage,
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