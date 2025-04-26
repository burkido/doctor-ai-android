package com.burkido.inbox.presentation.extension

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.Logger

internal fun Logger.logTabSwitch(tabName: String) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_tab_switch",
            extras = listOf(
                Param(key = "tab_name", value = tabName),
            ),
        ),
    )

internal fun Logger.logToggleFavorite(isFavorite: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_favorite_toggle",
            extras = listOf(
                Param(key = "is_favorite", value = isFavorite.toString()),
            ),
        ),
    )

internal fun Logger.logChatOpen(chatTitle: String) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_chat_open",
            extras = listOf(
                Param(key = "chat_title", value = chatTitle),
            ),
        ),
    )

internal fun Logger.logNewChatClick() =
    logEvent(
        AnalyticsEvent(
            type = "inbox_new_chat_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logEnterSelectionMode(initialItemId: Long) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_enter_selection_mode",
            extras = listOf(
                Param(key = "initial_item_id", value = initialItemId.toString()),
            ),
        ),
    )

internal fun Logger.logExitSelectionMode(selectedCount: Int) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_exit_selection_mode",
            extras = listOf(
                Param(key = "selected_count", value = selectedCount.toString()),
            ),
        ),
    )

internal fun Logger.logSelectAllToggle(isSelectAll: Boolean, itemCount: Int) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_select_all_toggle",
            extras = listOf(
                Param(key = "is_select_all", value = isSelectAll.toString()),
                Param(key = "item_count", value = itemCount.toString()),
            ),
        ),
    )

internal fun Logger.logDeleteChats(count: Int, chatTitles: List<String>) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_delete_chats",
            extras = listOf(
                Param(key = "count", value = count.toString()),
                Param(key = "chat_titles", value = chatTitles.joinToString(", ")),
            ),
        ),
    )

internal fun Logger.logClearInbox() =
    logEvent(
        AnalyticsEvent(
            type = "inbox_clear_all",
            extras = emptyList(),
        ),
    )

internal fun Logger.logAdImpression(position: Int) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_ad_impression",
            extras = listOf(
                Param(key = "position", value = position.toString()),
            ),
        ),
    )

internal fun Logger.logAdLoadFailure(position: Int, errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_ad_load_failure",
            extras = listOf(
                Param(key = "position", value = position.toString()),
                Param(key = "error", value = errorMessage),
            ),
        ),
    )

internal fun Logger.logBackPressed(isSelectionMode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "inbox_back_pressed",
            extras = listOf(
                Param(key = "is_selection_mode", value = isSelectionMode.toString()),
            ),
        ),
    )