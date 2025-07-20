package com.burkido.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.burkido.core.database.converter.SourceConverter
import com.burkido.core.database.dao.InboxDao
import com.burkido.core.database.dao.InboxMessageDao
import com.burkido.core.database.dao.MessageDao
import com.burkido.core.database.dao.MessageFtsDao
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.entity.MessageFtsEntity

@Database(
    entities = [
        InboxEntity::class,
        MessageEntity::class,
        MessageFtsEntity::class
    ],
    version = 1
)
@TypeConverters(SourceConverter::class)
internal abstract class MedicineAIDatabase : RoomDatabase() {
    abstract fun inboxDao(): InboxDao
    abstract fun inboxMessageDao(): InboxMessageDao
    abstract fun messageDao(): MessageDao
    abstract fun messageFtsDao(): MessageFtsDao
}