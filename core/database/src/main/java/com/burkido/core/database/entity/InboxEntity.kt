package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inbox")
data class InboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val icon: Int, // Store the resource name or URL if needed
    val timestamp: Long, // Use epoch time for easier sorting
    val isFavorite: Boolean = false,
    val lastMessage: String
)
