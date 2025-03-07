package com.burkido.chat.domain

data class Inbox(
    val topicTitle: String,
    val chatTitle: String,
    val isFavorite: Boolean,
    val icon: Int
)