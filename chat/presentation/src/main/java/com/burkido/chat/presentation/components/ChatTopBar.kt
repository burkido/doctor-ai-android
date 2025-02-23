package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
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
import com.burkido.presentation.designsystem.components.background.solarFlareShaderBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R

@Composable
fun ChatTopBar(
    topicTitle: String,
    selectedCount: Int,
    onBackClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteChatClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onDeleteSelectedMessages: () -> Unit,
    onClearSelection: () -> Unit
) {
    val (expanded, setExpanded) = remember { mutableStateOf(false) }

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
    ) {
        IconButton(
            onClick = if (selectedCount > 0) onClearSelection else onBackClick,
        ) {
            Icon(
                imageVector = if (selectedCount > 0)
                    Icons.Filled.Close else Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (selectedCount > 0) "Clear selection" else "Back",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Text(
            text = if (selectedCount > 0)
                "$selectedCount selected" else topicTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )

        if (selectedCount > 0) {
            IconButton(onClick = onDeleteSelectedMessages) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete selected",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        } else {
            Column {
                IconButton(onClick = { setExpanded(true) }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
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
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun ChatTopBarPreview() {
    MedicineAITheme {
        ChatTopBar(
            topicTitle = "Chat title",
            selectedCount = 0,
            onBackClick = {},
            onRenameClick = {},
            onDeleteChatClick = {},
            onNewChatClick = {},
            onDeleteSelectedMessages = {},
            onClearSelection = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ChatTopBarDeleteAvailablePreview() {
    MedicineAITheme {
        ChatTopBar(
            topicTitle = "Chat title",
            selectedCount = 2,
            onBackClick = {},
            onRenameClick = {},
            onDeleteChatClick = {},
            onNewChatClick = {},
            onDeleteSelectedMessages = {},
            onClearSelection = {}
        )
    }
}