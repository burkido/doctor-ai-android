package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.burkido.core.database.entity.MessageFtsEntity

@Dao
interface MessageFtsDao {

    @Query("""
        SELECT messages_fts.rowid, messages_fts.content
        FROM messages_fts
        JOIN messages ON messages_fts.rowid = messages.id
        JOIN inbox ON messages.inboxId = inbox.id
        WHERE messages_fts MATCH :query AND inbox.userId = :userId
    """)
    suspend fun searchMessages(query: String, userId: String): List<MessageFtsEntity>

    @Query("""
        SELECT COUNT(messages_fts.rowid)
        FROM messages_fts
        JOIN messages ON messages_fts.rowid = messages.id
        JOIN inbox ON messages.inboxId = inbox.id
        WHERE messages_fts MATCH :query AND inbox.userId = :userId
    """)
    suspend fun countSearchMessages(query: String, userId: String): Int
}