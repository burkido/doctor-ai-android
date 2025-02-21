package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.burkido.core.database.entity.InboxEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InboxDao {

    @Query("SELECT * FROM inbox ORDER BY timestamp DESC")
    fun getAllInboxItemsStream(): Flow<List<InboxEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInbox(inboxEntity: InboxEntity): Long

    @Query("UPDATE inbox SET lastMessage = :content, timestamp = :timestamp WHERE id = :inboxId")
    suspend fun updateLastMessage(inboxId: Long, content: String, timestamp: Long)

    @Query("UPDATE inbox SET chatTitle = :chatTitle WHERE id = :inboxId")
    suspend fun updateChatTitle(inboxId: Long, chatTitle: String)

    @Query("UPDATE inbox SET isFavorite = :isFavorite WHERE id = :inboxId")
    suspend fun updateFavorite(inboxId: Long, isFavorite: Boolean)

    @Query("DELETE FROM inbox WHERE id = :inboxId")
    suspend fun deleteInbox(inboxId: Long)

    @Query("DELETE FROM inbox WHERE id IN (:ids)")
    suspend fun deleteInboxes(ids: List<Long>)

    @Query("DELETE FROM inbox")
    suspend fun deleteAllInboxItems()
}