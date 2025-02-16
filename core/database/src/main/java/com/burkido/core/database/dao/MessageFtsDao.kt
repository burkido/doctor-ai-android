package com.burkido.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.burkido.core.database.entity.MessageFtsEntity

@Dao
interface MessageFtsDao {

    @Query("SELECT rowid, content FROM messages_fts WHERE messages_fts MATCH :query")
    suspend fun searchMessages(query: String): List<MessageFtsEntity>

    @Query("SELECT COUNT(rowid) FROM messages_fts WHERE messages_fts MATCH :query")
    suspend fun countSearchMessages(query: String): Int
}