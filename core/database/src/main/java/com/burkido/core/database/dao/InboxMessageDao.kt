package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.burkido.core.database.model.InboxResource
import kotlinx.coroutines.flow.Flow

@Dao
interface InboxMessageDao {

    @Query(
        """
    SELECT
        inbox.id AS id,
        inbox.topicTitle AS topicTitle,
        inbox.chatTitle AS chatTitle,
        messages.content AS lastMessage,
        MAX(messages.timestamp) AS timestamp,
        inbox.isFavorite AS isFavorite,
        inbox.icon AS icon
    FROM inbox
    LEFT JOIN messages ON inbox.id = messages.inboxId
    GROUP BY inbox.id
    ORDER BY MAX(messages.timestamp) DESC
"""
    )
    fun getInboxItemsWithLatestMessage(): Flow<List<InboxResource>>
}