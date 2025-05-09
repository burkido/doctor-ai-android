package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.burkido.core.database.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query(
        """
        SELECT messages.* FROM messages 
        INNER JOIN inbox ON messages.inboxId = inbox.id 
        WHERE messages.inboxId = :inboxId AND inbox.userId = :userId 
        ORDER BY messages.timestamp DESC
    """
    )
    fun getMessagesByInboxId(inboxId: Long, userId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(messageEntity: MessageEntity): Long

    @Query(
        """
        UPDATE messages SET failed = :failed 
        WHERE id = :messageId AND inboxId IN (
            SELECT id FROM inbox WHERE userId = :userId
        )
    """
    )
    suspend fun updateMessageFailure(messageId: Long, failed: Boolean, userId: String)

    @Query(
        """
        UPDATE messages SET isRead = :isRead 
        WHERE id = :messageId AND inboxId IN (
            SELECT id FROM inbox WHERE userId = :userId
        )
    """
    )
    suspend fun updateMessageRead(messageId: Long, isRead: Boolean, userId: String)

    @Query(
        """
    UPDATE messages SET hasSufficientCredit = :hasSufficientCredit
    WHERE id = :messageId AND inboxId IN (
        SELECT id FROM inbox WHERE userId = :userId
    )
    """
    )
    suspend fun updateMessageCreditSufficiency(
        messageId: Long,
        hasSufficientCredit: Boolean,
        userId: String
    )

    @Query(
        """
        UPDATE messages SET content = :content, timestamp = :timestamp 
        WHERE id = :messageId AND inboxId IN (
            SELECT id FROM inbox WHERE userId = :userId
        )
    """
    )
    suspend fun updateMessage(messageId: Long, content: String, timestamp: Long, userId: String)

    @Query(
        """
        DELETE FROM messages 
        WHERE id IN (:messageIds) AND inboxId IN (
            SELECT id FROM inbox WHERE userId = :userId
        )
    """
    )
    suspend fun deleteSelectedMessages(messageIds: List<Long>, userId: String)

    @Query(
        """
        DELETE FROM messages 
        WHERE inboxId = :inboxId AND inboxId IN (
            SELECT id FROM inbox WHERE userId = :userId
        )
    """
    )
    suspend fun deleteMessagesByInboxId(inboxId: Long, userId: String)

    @Query(
        """
        SELECT * FROM messages
        WHERE messages.id IN (:messageIds)
    """
    )
    suspend fun getMessagesByIds(messageIds: List<Long>): List<MessageEntity>
}