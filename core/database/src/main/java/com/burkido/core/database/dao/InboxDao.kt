package com.burkido.core.database.dao

import androidx.room.*
import com.burkido.core.database.entity.InboxEntity

@Dao
interface InboxDao {

    @Query("SELECT * FROM inbox ORDER BY timestamp DESC")
    suspend fun getAllInboxItems(): List<InboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInbox(inboxEntity: InboxEntity): Long

    @Query("DELETE FROM inbox WHERE id = :inboxId")
    suspend fun deleteInbox(inboxId: Long)

    @Query("UPDATE inbox SET lastMessage = :content, timestamp = :timestamp WHERE id = :inboxId")
    suspend fun updateLastMessage(inboxId: Long, content: String, timestamp: Long)
}