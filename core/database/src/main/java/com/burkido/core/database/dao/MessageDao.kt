package com.burkido.core.database.dao

import androidx.room.*
import com.burkido.core.database.entity.MessageEntity

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    suspend fun getAllMessages(): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(messageEntity: MessageEntity): Long

    @Upsert
    suspend fun upsertMessage(messageEntity: MessageEntity): Long

    @Delete
    suspend fun deleteMessage(messageEntity: MessageEntity)

    @Update
    suspend fun updateMessage(messageEntity: MessageEntity)
}