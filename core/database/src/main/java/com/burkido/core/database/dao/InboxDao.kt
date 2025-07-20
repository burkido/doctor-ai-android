package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.burkido.core.database.entity.InboxEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InboxDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInbox(inboxEntity: InboxEntity): Long

    @Query("SELECT * FROM inbox WHERE userId = :userId ORDER BY id DESC")
    fun getInboxesByUserId(userId: String): Flow<List<InboxEntity>>

    @Query("UPDATE inbox SET chatTitle = :chatTitle WHERE id = :inboxId AND userId = :userId")
    suspend fun updateChatTitle(inboxId: Long, chatTitle: String, userId: String)

    @Query("UPDATE inbox SET isFavorite = :isFavorite WHERE id = :inboxId AND userId = :userId")
    suspend fun updateFavorite(inboxId: Long, isFavorite: Boolean, userId: String)

    @Query("DELETE FROM inbox WHERE id = :inboxId AND userId = :userId")
    suspend fun deleteInbox(inboxId: Long, userId: String)

    @Query("DELETE FROM inbox WHERE id IN (:ids) AND userId = :userId")
    suspend fun deleteInboxes(ids: Set<Long>, userId: String)

    @Query("DELETE FROM inbox WHERE userId = :userId")
    suspend fun deleteAllInboxItemsForUser(userId: String)
    
    @Query("DELETE FROM inbox")
    suspend fun deleteAllInboxItems()
}