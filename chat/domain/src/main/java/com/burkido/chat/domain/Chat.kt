package com.burkido.chat.domain

data class Chat(
    val chatTitle: String,
    val topicTitle: String,
    val icon: Int,
    val messages: List<Message>
)