package com.burkido.inbox.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.inbox.presentation.components.icons.BookmarkBorderIcon
import com.burkido.inbox.presentation.components.icons.BookmarkFilledIcon
import com.burkido.inbox.presentation.extension.logChatOpen
import com.burkido.inbox.presentation.extension.logToggleFavorite
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.UiText
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.inbox.presentation.R

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InboxListItem(
    item: InboxUi,
    modifier: Modifier = Modifier,
    onFavoriteClick: (Long) -> Unit,
    onChatClick: (Long, String, String, Int) -> Unit,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onLongClick: () -> Unit,
    onToggleSelection: () -> Unit
) {
    val logger = LocalAnalyticsHelper.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) {
                        onToggleSelection()
                    } else {
                        logger.logChatOpen(item.chatTitle)
                        onChatClick(item.id, item.topicTitle, item.chatTitle, item.appIcon)
                    }
                },
                onLongClick = onLongClick
            )
            .background(if (isSelectionMode) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.background)
    ) {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .let {
                    if (isSelected) {
                        it.background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                    } else {
                        it
                    }
                },
            leadingContent = {
                if (isSelectionMode) {
                    Icon(
                        imageVector = if (isSelected) {
                            Icons.Default.CheckCircle
                        } else {
                            ImageVector.vectorResource(R.drawable.ic_baseline_radio_button_unchecked_24)
                        },
                        contentDescription = if (isSelected) {
                            stringResource(R.string.selected_item_cd)
                        } else {
                            stringResource(R.string.unselected_item_cd)
                        },
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = item.appIcon),
                        contentDescription = stringResource(R.string.app_icon_cd),
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
            overlineContent = {
                Text(
                    text = item.chatTitle,
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            headlineContent = {
                if (item.topicTitle.isNotEmpty()) {
                    Text(
                        text = item.topicTitle,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.extraSmall)
                    )
                }
            },
            supportingContent = {
                Text(
                    text = item.lastMessage,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.extraSmall)
                )
            },
            trailingContent = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.date.asString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                    if (!isSelectionMode) {
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
                        Icon(
                            imageVector = if (item.isFavorite) BookmarkFilledIcon else BookmarkBorderIcon,
                            contentDescription = null,
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    logger.logToggleFavorite(!item.isFavorite)
                                    onFavoriteClick(item.id)
                                }
                        )
                    }
                }
            }
        )
        HorizontalDivider()
    }
}

@PreviewLightDark
@Composable
private fun InboxListItemPreview() {
    MedicineAITheme {
        InboxListItem(
            item = InboxUi(
                id = 1,
                appIcon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                topicTitle = "Topic 1",
                chatTitle = "Chat 1",
                lastMessage = "Last message in chat 1",
                date = UiText.DynamicString("01.01.2021"),
                isFavorite = true,
                isPremium = false
            ),
            onFavoriteClick = { },
            onChatClick = { _, _, _, _ -> },
            onLongClick = { },
            onToggleSelection = { },
        )
    }
}