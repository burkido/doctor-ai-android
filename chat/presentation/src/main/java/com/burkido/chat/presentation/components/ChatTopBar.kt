package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.chat.presentation.ChatAction
import com.burkido.chat.presentation.ChatState
import com.burkido.chat.presentation.type.TopBarState
import com.burkido.presentation.designsystem.components.background.solarFlareShaderBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R

@Composable
fun ChatTopAppBar(
    state: ChatState,
    onAction: (ChatAction) -> Unit,
) {
    ChatTopBar(
        topicTitle = state.chatTitle,
        selectedCount = state.selectedMessageIds.size,
        topBarState = state.topBarState,
        onBackClick = { onAction(ChatAction.OnBackClick) },
        onRenameClick = { onAction(ChatAction.OnRenameClick) },
        onDeleteChatClick = { onAction(ChatAction.OnDeleteChatClick) },
        onNewChatClick = { onAction(ChatAction.OnNewChatClick) },
        onSearchClick = { onAction(ChatAction.OnSearchClick) },
        onSearchQueryChanged = { query -> onAction(ChatAction.OnSearchQueryChanged(query)) },
        onNextSearchResult = { onAction(ChatAction.OnNextSearchResult) },
        onPreviousSearchResult = { onAction(ChatAction.OnPreviousSearchResult) },
        onSearchClosed = { onAction(ChatAction.OnSearchClosed) },
        searchQuery = state.searchQuery,
        searchResultCount = state.searchResultCount,
        currentSearchResultIndex = state.currentSearchResultIndex,
        isSearchActive = state.isSearchActive,
        onDeleteSelectedMessages = { onAction(ChatAction.OnDeleteSelectedMessages(state.selectedMessageIds)) },
        onClearSelection = { onAction(ChatAction.OnClearSelections) }
    )
}

/**
 * Main ChatTopBar composable that determines which specific TopBar to display based on the current state
 */
@Composable
fun ChatTopBar(
    topicTitle: String,
    selectedCount: Int,
    topBarState: TopBarState = TopBarState.DEFAULT,
    onBackClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteChatClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onDeleteSelectedMessages: () -> Unit,
    onClearSelection: () -> Unit,
    onSearchClick: () -> Unit,
    onSearchClosed: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onNextSearchResult: () -> Unit,
    onPreviousSearchResult: () -> Unit,
    searchQuery: String = "",
    searchResultCount: Int = 0,
    currentSearchResultIndex: Int = -1,
    isSearchActive: Boolean = false
) {
    when (topBarState) {
        TopBarState.DEFAULT -> DefaultChatTopBar(
            topicTitle = topicTitle,
            onBackClick = onBackClick,
            onRenameClick = onRenameClick,
            onDeleteChatClick = onDeleteChatClick,
            onNewChatClick = onNewChatClick,
            onSearchClick = onSearchClick
        )
        TopBarState.SEARCH -> SearchChatTopBar(
            onBackClick = onSearchClosed,
            searchQuery = searchQuery,
            onSearchQueryChanged = onSearchQueryChanged,
            onNextClick = onNextSearchResult,
            onPreviousClick = onPreviousSearchResult,
            resultCount = searchResultCount,
            currentResultIndex = currentSearchResultIndex,
            isSearchActive = isSearchActive
        )
        TopBarState.SELECTION -> SelectionChatTopBar(
            selectedCount = selectedCount,
            onClearSelection = onClearSelection,
            onDeleteSelectedMessages = onDeleteSelectedMessages
        )
    }
}

/**
 * TopBar displayed in the default state
 */
@Composable
fun DefaultChatTopBar(
    topicTitle: String,
    onBackClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteChatClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val (expanded, setExpanded) = remember { mutableStateOf(false) }

    TopBarContainer {
        // Left icon
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // Title
        Text(
            text = topicTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )

        // Right icons
        Column {
            Row {
                // Search icon removed from here

                IconButton(onClick = { setExpanded(true) }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { setExpanded(false) },
                modifier = Modifier.clip(RoundedCornerShape(16.dp))
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.rename),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_rename_chat_title),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    onClick = onRenameClick
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.delete_chat),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.cd_delete_chat),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    onClick = onDeleteChatClick
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.new_chat),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AddCircle,
                            contentDescription = stringResource(R.string.cd_new_chat),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    onClick = onNewChatClick
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.search),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    onClick = onSearchClick
                )
            }
        }
    }
}

/**
 * TopBar displayed when in search mode
 */
@Composable
fun SearchChatTopBar(
    onBackClick: () -> Unit,
    searchQuery: String = "",
    onSearchQueryChanged: (String) -> Unit = {},
    onNextClick: () -> Unit = {},
    onPreviousClick: () -> Unit = {},
    resultCount: Int = 0,
    currentResultIndex: Int = -1,
    isSearchActive: Boolean = false
) {
    TopBarContainer {
        // Left icon
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close Search",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // Search input field - use RowScope extension for Box
        Box(
            modifier = Modifier
                .weight(1f) // Now this is in RowScope from the TopBarContainer
                .padding(horizontal = MaterialTheme.spacing.small)
        ) {
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_messages_hint),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        // Right area - search navigation controls
        if (isSearchActive && searchQuery.isNotBlank()) {
            if (resultCount > 0) {
                // Result counter with improved visibility
                Text(
                    text = "${currentResultIndex + 1}/$resultCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(end = MaterialTheme.spacing.extraSmall)
                        .align(Alignment.CenterVertically)
                )

                IconButton(
                    onClick = onPreviousClick,
                    enabled = resultCount > 1
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.cd_previous_search_result),
                        tint = if (resultCount > 1) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                    )
                }

                IconButton(
                    onClick = onNextClick,
                    enabled = resultCount > 1
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_next_search_result),
                        tint = if (resultCount > 1) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                    )
                }
            } else {
                // Show "No results" when there's an active search but no matches
                Text(
                    text = stringResource(R.string.no_results),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                    modifier = Modifier
                        .padding(end = MaterialTheme.spacing.medium)
                        .align(Alignment.CenterVertically)
                )
            }
        }
    }
}

/**
 * TopBar displayed when in selection mode
 */
@Composable
fun SelectionChatTopBar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onDeleteSelectedMessages: () -> Unit
) {
    TopBarContainer {
        // Left icon
        IconButton(onClick = onClearSelection) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear Selection",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // Title
        Text(
            text = "$selectedCount selected",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )

        // Right icon
        IconButton(onClick = onDeleteSelectedMessages) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete selected",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/**
 * Common container for all top bars
 */
@Composable
private fun TopBarContainer(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .solarFlareShaderBackground(
                baseColor = MaterialTheme.colorScheme.primaryContainer,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainer
            )
            .height(120.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = { content() }
    )
}

@PreviewLightDark
@Composable
fun DefaultChatTopBarPreview() {
    MedicineAITheme {
        DefaultChatTopBar(
            topicTitle = "Chat title",
            onBackClick = {},
            onRenameClick = {},
            onDeleteChatClick = {},
            onNewChatClick = {},
            onSearchClick = {}
        )
    }
}

@PreviewLightDark
@Composable
fun SelectionChatTopBarPreview() {
    MedicineAITheme {
        SelectionChatTopBar(
            selectedCount = 3,
            onClearSelection = {},
            onDeleteSelectedMessages = {}
        )
    }
}

@PreviewLightDark
@Composable
fun SearchChatTopBarPreview() {
    MedicineAITheme {
        SearchChatTopBar(
            onBackClick = {}
        )
    }
}