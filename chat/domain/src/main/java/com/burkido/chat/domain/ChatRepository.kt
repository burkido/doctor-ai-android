package com.burkido.chat.domain

import com.burkido.core.model.data.chat.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {

    fun getMessages(): Flow<List<Message>>

    suspend fun sendMessage(message: Message)

    suspend fun updateMessage(inboxId: Long, message: Message)

    suspend fun deleteMessage(id: Long)

    suspend fun deleteAllMessages(inboxId: Long)
}