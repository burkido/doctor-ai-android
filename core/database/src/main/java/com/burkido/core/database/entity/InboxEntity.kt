package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inbox")
data class InboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val chatTitle: String,
    val topicTitle: String,
    val icon: Int,
    val isFavorite: Boolean = false
)