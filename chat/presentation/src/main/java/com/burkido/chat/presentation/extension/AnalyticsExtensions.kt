package com.burkido.chat.presentation.extension

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.AnalyticsEvent.Types
import com.medicineai.core.analytics.AnalyticsEvent.ParamKeys
import com.medicineai.core.analytics.Logger

internal fun Logger.logSendMessage(messageLength: Int, chatTopic: String, chatId: Long) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_SEND_MESSAGE,
            extras = listOf(
                Param(key = ParamKeys.MESSAGE_LENGTH, value = messageLength.toString()),
                Param(key = "chat_topic", value = chatTopic),
                Param(key = ParamKeys.CHAT_ID, value = chatId.toString()),
            ),
        ),
    )

internal fun Logger.logSelectMessage(messageId: Long, messageType: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_SELECT_MESSAGE,
            extras = listOf(
                Param(key = ParamKeys.MESSAGE_ID, value = messageId.toString()),
                Param(key = ParamKeys.MESSAGE_TYPE, value = messageType),
            ),
        ),
    )

internal fun Logger.logDeleteMessage(
    messageId: Long,
    messageType: String,
    chatTopic: String,
    chatId: Long
) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_DELETE_MESSAGE,
            extras = listOf(
                Param(key = ParamKeys.MESSAGE_ID, value = messageId.toString()),
                Param(key = ParamKeys.MESSAGE_TYPE, value = messageType),
                Param(key = "chat_topic", value = chatTopic),
                Param(key = ParamKeys.CHAT_ID, value = chatId.toString()),
            ),
        ),
    )

internal fun Logger.logJumpToBottom() =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_JUMP_TO_BOTTOM,
            extras = emptyList(),
        ),
    )

internal fun Logger.logDeleteMessages(count: Int, messageIds: List<Long>) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_DELETE_MESSAGES,
            extras = listOf(
                Param(key = ParamKeys.SELECTION_COUNT, value = count.toString()),
                Param(key = ParamKeys.MESSAGE_ID, value = messageIds.joinToString(",")),
            ),
        ),
    )

internal fun Logger.logRenameChatClick(currentTitle: String, chatId: Long) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_RENAME_CLICK,
            extras = listOf(
                Param(key = ParamKeys.OLD_TITLE, value = currentTitle),
                Param(key = ParamKeys.CHAT_ID, value = chatId.toString()),
            ),
        ),
    )

internal fun Logger.logRenameChatSubmit(oldTitle: String, newTitle: String, chatId: Long) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_RENAME_SUBMIT,
            extras = listOf(
                Param(key = ParamKeys.OLD_TITLE, value = oldTitle),
                Param(key = ParamKeys.NEW_TITLE, value = newTitle),
                Param(key = ParamKeys.CHAT_ID, value = chatId.toString()),
            ),
        ),
    )

internal fun Logger.logDeleteChatClick(chatTitle: String, chatId: Long, messageCount: Int) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_DELETE_CLICK,
            extras = listOf(
                Param(key = "chat_title", value = chatTitle),
                Param(key = ParamKeys.CHAT_ID, value = chatId.toString()),
                Param(key = "message_count", value = messageCount.toString()),
            ),
        ),
    )

internal fun Logger.logNewChatClick(currentChatId: Long) =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_NEW_CLICK,
            extras = listOf(
                Param(key = "current_chat_id", value = currentChatId.toString()),
            ),
        ),
    )

internal fun Logger.logClickUpgrade() =
    logEvent(
        AnalyticsEvent(
            type = Types.CHAT_CLICK_UPGRADE,
        )
    )