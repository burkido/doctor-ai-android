package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.burkido.core.database.entity.MessageFtsEntity

@Dao
interface MessageFtsDao {

    @Query("""
        SELECT messages_fts.rowid
        FROM messages_fts
        JOIN messages ON messages_fts.rowid = messages.id
        JOIN inbox ON messages.inboxId = inbox.id
        WHERE messages_fts MATCH :query AND inbox.userId = :userId AND messages.inboxId = :inboxId
    """)
    suspend fun searchMessagesByInbox(query: String, userId: String, inboxId: Long): List<Long>

    @Query("""
        SELECT COUNT(messages_fts.rowid)
        FROM messages_fts
        JOIN messages ON messages_fts.rowid = messages.id
        JOIN inbox ON messages.inboxId = inbox.id
        WHERE messages_fts MATCH :query AND inbox.userId = :userId AND messages.inboxId = :inboxId
    """)
    suspend fun countSearchMessagesByInbox(query: String, userId: String, inboxId: Long): Int
}