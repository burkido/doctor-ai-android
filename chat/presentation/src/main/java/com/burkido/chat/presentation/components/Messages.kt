package com.burkido.chat.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.chat.domain.MessageRead
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@Composable
fun ChatMessages(
    modifier: Modifier = Modifier,
    isCreditOver: Boolean,
    messages: List<MessageRead>,
    selectedMessageIds: Set<Long>,
    listState: LazyListState,
    onToggleSelection: (Long) -> Unit,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: (Long, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val jumpThresholdPx = with(LocalDensity.current) { JumpToBottomThreshold.toPx() }

    // derivedStateOf is good for optimizing state reads based on other state (listState)
    val jumpToBottomButtonEnabled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > jumpThresholdPx
        }
    }

    // Pre-calculate the last message timestamp once outside the LazyColumn if needed often
    // val lastMessageTimestamp = messages.firstOrNull()?.timestamp // Assuming reversed list means first() is newest

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium), // Example spacing
            reverseLayout = true,
            state = listState,
        ) {
            itemsIndexed(
                items = messages,
                key = { _, item -> item.id },
                contentType = { _, item -> item.role }
            ) { index, message ->

                // Remember the calculation based on adjacent items
                val showDateHeader = remember(messages.size, index, message.timestamp) {
                    val nextMessageTimestamp = messages.getOrNull(index + 1)?.timestamp
                    index == messages.lastIndex || nextMessageTimestamp == null || !isSameDay(message.timestamp, nextMessageTimestamp)
                }

                // Determine if it's the visually last assistant message (newest in reversed list)
                // Check against the first item since list is reversed.
                val isNewestMessage = index == 0
                val isAssistantRole = message.role == "assistant"
                val isLastAndAssistantMessage = isNewestMessage && isAssistantRole

                MessageItem(
                    message = message,
                    isSelected = selectedMessageIds.contains(message.id),
                    isCreditOver = isCreditOver,
                    isLastAndAssistantMessage = isLastAndAssistantMessage,
                    listState = listState,
                    onLongClick = { onToggleSelection(message.id) },
                    onClick = {
                        // Only trigger toggle if already in selection mode
                        if (selectedMessageIds.isNotEmpty()) {
                            onToggleSelection(message.id)
                        }
                    },
                    onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                    onWatchAdsClick = onWatchAdsClick,
                    onRefreshClick = onRefreshClick,
                )

                if (showDateHeader) {
                    DateHeader(timestamp = message.timestamp)
                }
            }
        }

        JumpToBottom(
            enabled = jumpToBottomButtonEnabled,
            onClicked = { scope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = MaterialTheme.spacing.medium)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageItem(
    message: MessageRead,
    isSelected: Boolean,
    isCreditOver: Boolean,
    isLastAndAssistantMessage: Boolean,
    listState: LazyListState,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: (Long, String) -> Unit,
) {
    val backgroundModifier = if (isSelected) {
        Modifier.background(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            shape = MaterialTheme.shapes.small
        )
    } else {
        Modifier
    }

    val combinedModifier = Modifier
        .fillMaxWidth()
        .then(backgroundModifier)
        .combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
        .padding(
            horizontal = MaterialTheme.spacing.medium,
            vertical = MaterialTheme.spacing.small
        )

    Row(
        modifier = combinedModifier,
        verticalAlignment = Alignment.Top
    ) {


        if (message.role == "assistant") {
            MedicineAILogo(modifier = Modifier.padding(top = 2.dp)) // Adjust padding if needed
        } else {
            Icon(
                imageVector = PersonIcon,
                contentDescription = stringResource(R.string.cd_user_profile_icon),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.CenterVertically)
            )
        }

        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))

        // Condition: Not credit over, is the newest assistant message, and hasn't been 'read' (animation finished)
        if (!isCreditOver && isLastAndAssistantMessage && !message.isRead) {
            TypewriterText(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                onFinished = { onAssistantMessageAnimationIsOver(message.id) },
                modifier = Modifier.weight(1f),
                listState = listState
            )
        } else {
            GeneralMessage(
                id = message.id,
                content = message.content,
                timestamp = message.timestamp,
                failed = message.failed,
                isCreditOver = isCreditOver,
                isLastAssistantMessage = isLastAndAssistantMessage,
                modifier = Modifier.weight(1f),
                onRefreshClick = onRefreshClick,
                onWatchAdsClick = onWatchAdsClick
            )
        }
    }
}


// Helper function using java.time (preferred)
private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    // Handle potential edge case where timestamps are invalid
    if (timestamp1 <= 0 || timestamp2 <= 0) return false
    try {
        val date1 = Instant.ofEpochMilli(timestamp1).atZone(ZoneId.systemDefault()).toLocalDate()
        val date2 = Instant.ofEpochMilli(timestamp2).atZone(ZoneId.systemDefault()).toLocalDate()
        return date1 == date2
    } catch (e: Exception) {
        // Log error or handle unexpected timestamp values
        return false // Or throw, depending on requirements
    }
}

inline fun Modifier.conditional(
    condition: Boolean,
    ifTrue: Modifier.() -> Modifier,
    ifFalse: Modifier.() -> Modifier = { this },
): Modifier = if (condition) {
    then(ifTrue(Modifier))
} else {
    then(ifFalse(Modifier))
}

@Preview(showBackground = true)
@Composable
fun ChatMessagesPreview() {
    MedicineAITheme {
        val messages = listOf(
            MessageRead(content = "Hi", timestamp = System.currentTimeMillis() - 4, role = "user"),
            MessageRead(
                content = "Hello! How can I help you today?",
                timestamp = System.currentTimeMillis() - 3,
                role = "assistant"
            ),
            MessageRead(
                content = "I have a back pain. What should I do?",
                timestamp = System.currentTimeMillis() - 2,
                role = "user"
            ),
            MessageRead(
                content = "Please take şlsd fmglşdkmlkdfmg lkdfmlk gdfmgbreaks and do some stretching exercises.",
                timestamp = System.currentTimeMillis() - 1,
                role = "assistant",
                isRead = true,
                failed = true
            )
        )

        ChatMessages(
            isCreditOver = false,
            messages = messages,
            selectedMessageIds = emptySet(),
            listState = rememberLazyListState(),
            onToggleSelection = {},
            onAssistantMessageAnimationIsOver = {},
            onWatchAdsClick = {},
            onRefreshClick = { _, _ -> }
        )
    }
}

private val JumpToBottomThreshold = 56.dp