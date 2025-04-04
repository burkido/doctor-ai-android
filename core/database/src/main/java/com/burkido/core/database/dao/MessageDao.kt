package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.model.ChatResource
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages WHERE inboxId = :inboxId ORDER BY timestamp DESC")
    fun getChatByInboxIdStream(inboxId: Long): Flow<List<ChatResource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(messageEntity: MessageEntity): Long

    @Query("UPDATE messages SET failed = :failed WHERE id = :messageId")
    suspend fun updateMessageFailure(messageId: Long, failed: Boolean)

    @Query("UPDATE messages SET isRead = :isRead WHERE id = :messageId")
    suspend fun updateMessageRead(messageId: Long, isRead: Boolean)

    @Query("UPDATE messages SET content = :content, timestamp = :timestamp WHERE id = :messageId")
    suspend fun updateMessage(messageId: Long, content: String, timestamp: Long)

    @Query("DELETE FROM messages WHERE id IN (:messageIds)")
    suspend fun deleteSelectedMessages(messageIds: List<Long>)

    @Query("DELETE FROM messages WHERE inboxId = :inboxId")
    suspend fun deleteMessagesByInboxId(inboxId: Long)
}