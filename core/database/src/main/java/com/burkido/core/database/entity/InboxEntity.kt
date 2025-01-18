package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inbox")
data class InboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatTitle: String,
    val topicTitle: String,
    val namespace: String,
    val icon: Int,
    val timestamp: Long,
    val isFavorite: Boolean = false,
    val lastMessage: String
)