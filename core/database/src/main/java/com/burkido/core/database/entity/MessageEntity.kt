package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Represents a message entity in the database.
 *
 * @property id The unique identifier of the message.
 * @property inboxId The identifier of the inbox to which this message belongs.
 * @property content The content of the message.
 * @property timestamp The timestamp when the message was sent.
 * @property role The role of the sender (e.g., user, assistant, system).
 * @property icon The icon associated with the message.
 * @property failed Indicates whether the message failed to send.
 * @property isRead Indicates whether the message has been read. Animate the message if it is not read.
 * @property sourcesJson Serialized JSON list of sources associated with the message.
 */
@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = InboxEntity::class,
            parentColumns = ["id"],
            childColumns = ["inboxId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inboxId: Long,
    val content: String,
    val timestamp: Long,
    val role: String,
    val icon: Int,
    val failed: Boolean = false,
    val isRead: Boolean = false,
    val hasSufficientCredit: Boolean = false,
    val sourcesJson: String = ""
)
