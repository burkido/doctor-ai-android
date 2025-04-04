package com.burkido.core.database.model

import com.burkido.core.database.entity.MessageEntity

data class ChatResource(
    val chatTitle: String,
    val topicTitle: String,
    val icon: Int,
    val messages: List<MessageEntity>
)