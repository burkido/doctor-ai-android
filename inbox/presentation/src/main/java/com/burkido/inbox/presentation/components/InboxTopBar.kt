package com.burkido.inbox.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.inbox.presentation.components.icons.DeselectAllIcon
import com.burkido.inbox.presentation.components.icons.SelectAllIcon
import com.burkido.inbox.presentation.extension.logNewChatClick
import com.burkido.inbox.presentation.extension.logSelectAllToggle
import com.burkido.presentation.designsystem.components.background.solarFlareShaderBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.inbox.presentation.R

@Composable
fun InboxTopBar(
    topBarContentType: TopBarContentType,
    onNewChatClick: () -> Unit,
    selectedCount: Int = 0,
    isAllSelected: Boolean = false,
    onDeleteClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSelectAllClick: () -> Unit
) {
    val logger = LocalAnalyticsHelper.current
    
    val topBarState = InboxTopBarState(
        contentType = topBarContentType,
        selectedCount = selectedCount,
        isAllSelected = isAllSelected
    )
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .solarFlareShaderBackground(
                baseColor = MaterialTheme.colorScheme.primaryContainer,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainer
            )
            .statusBarsPadding()
            .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.large),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = topBarState,
            transitionSpec = { topBarContentTransform() },
            modifier = Modifier.fillMaxWidth(),
            label = "TopBarAnimation"
        ) { state ->
            when (state.contentType) {
                TopBarContentType.SELECTION -> SelectionModeContent(
                    selectedCount = state.selectedCount,
                    isAllSelected = state.isAllSelected,
                    onSelectAllClick = {
                        logger.logSelectAllToggle(!isAllSelected, selectedCount)
                        onSelectAllClick()
                    },
                    onDeleteClick = onDeleteClick,
                    onCancelClick = onCancelClick
                )
                TopBarContentType.DEFAULT -> DefaultContent(
                    onNewChatClick = {
                        logger.logNewChatClick()
                        onNewChatClick()
                    }
                )
            }
        }
    }
}

/**
 * The transition specification for top bar content changes.
 */
private fun AnimatedContentTransitionScope<InboxTopBarState>.topBarContentTransform(): ContentTransform {
    return if (targetState.contentType == TopBarContentType.SELECTION) {
        // Entering selection mode
        (slideInVertically(animationSpec = tween(300)) { height -> -height } + fadeIn(animationSpec = tween(150)))
            .togetherWith(slideOutVertically(animationSpec = tween(300)) { height -> height } + fadeOut(animationSpec = tween(150)))
    } else {
        // Exiting selection mode
        (slideInVertically(animationSpec = tween(300)) { height -> height } + fadeIn(animationSpec = tween(150)))
            .togetherWith(slideOutVertically(animationSpec = tween(300)) { height -> -height } + fadeOut(animationSpec = tween(150)))
    }.using(SizeTransform(clip = false))
}

/**
 * Content displayed when in selection mode.
 */
@Composable
private fun SelectionModeContent(
    selectedCount: Int,
    isAllSelected: Boolean,
    onSelectAllClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$selectedCount selected",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            Icon(
                imageVector = if (isAllSelected) DeselectAllIcon else SelectAllIcon,
                contentDescription = stringResource(if (isAllSelected) R.string.cd_deselect_all else R.string.cd_select_all),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onSelectAllClick)
                    .padding(MaterialTheme.spacing.extraSmall)
            )
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.cd_delete_selected),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onDeleteClick)
                    .padding(MaterialTheme.spacing.extraSmall)
            )
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.cd_cancel_selection),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.small
                    )
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onCancelClick)
                    .padding(MaterialTheme.spacing.extraSmall)
            )
        }
    }
}

/**
 * Content displayed when in default mode.
 */
@Composable
private fun DefaultContent(
    onNewChatClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.chats),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        NewChatIcon(onClick = onNewChatClick)
    }
}

@Composable
private fun NewChatIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small
            )
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(MaterialTheme.spacing.extraSmall)
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.new_chat_icon_cd),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@PreviewLightDark
@Composable
private fun TopAppBarPreview() {
    MedicineAITheme {
        InboxTopBar(
            topBarContentType = TopBarContentType.DEFAULT,
            onNewChatClick = {},
            onDeleteClick = {},
            onCancelClick = {},
            onSelectAllClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun TopAppBarSelectionModePreview() {
    MedicineAITheme {
        InboxTopBar(
            topBarContentType = TopBarContentType.SELECTION,
            isAllSelected = false,
            onNewChatClick = {},
            selectedCount = 3,
            onDeleteClick = {},
            onCancelClick = {},
            onSelectAllClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SelectionContentPreview() {
    MedicineAITheme {
        SelectionModeContent(
            selectedCount = 3,
            isAllSelected = false,
            onSelectAllClick = {},
            onDeleteClick = {},
            onCancelClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun DefaultContentPreview() {
    MedicineAITheme {
        DefaultContent(
            onNewChatClick = {}
        )
    }
}