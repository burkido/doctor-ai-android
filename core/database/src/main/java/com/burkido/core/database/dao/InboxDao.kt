package com.burkido.core.database.dao

import androidx.room.*
import com.burkido.core.database.entity.InboxEntity

@Dao
interface InboxDao {

    @Query("SELECT * FROM inbox ORDER BY timestamp DESC")
    suspend fun getAllInboxItems(): List<InboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInbox(inboxEntity: InboxEntity): Long

    @Delete
    suspend fun deleteInbox(inboxEntity: InboxEntity)

    @Update
    suspend fun updateInbox(inboxEntity: InboxEntity)

    @Query("UPDATE inbox SET lastMessage = :content, timestamp = :timestamp WHERE id = :inboxId")
    suspend fun updateLastMessage(inboxId: Long, content: String, timestamp: Long)
}