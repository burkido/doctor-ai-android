package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.model.ChatResource
import com.burkido.core.database.model.InboxResource
import kotlinx.coroutines.flow.Flow

@Dao
interface InboxMessageDao {

    @Transaction
    @Query(
        """
    SELECT
        inbox.id AS id,
        inbox.topicTitle AS topicTitle,
        inbox.chatTitle AS chatTitle,
        COALESCE(messages.content, '') AS lastMessage,
        COALESCE(MAX(messages.timestamp), 0) AS timestamp,
        inbox.isFavorite AS isFavorite,
        inbox.icon AS icon
    FROM inbox
    LEFT JOIN messages ON inbox.id = messages.inboxId
    GROUP BY inbox.id
    ORDER BY COALESCE(MAX(messages.timestamp), 0) DESC
"""
    )
    fun getInboxItemsWithLatestMessage(): Flow<List<InboxResource>>

    @Transaction
    @Query("""
    SELECT 
        inbox.chatTitle AS chatTitle,
        inbox.topicTitle AS topicTitle,
        inbox.icon AS icon
    FROM inbox
    WHERE inbox.id = :inboxId
""")
    fun getChatResourceStream(inboxId: Long): Flow<ChatResource>
}