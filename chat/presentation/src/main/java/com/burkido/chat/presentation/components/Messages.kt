package com.burkido.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.chat.presentation.MessageType
import com.burkido.chat.presentation.MessageUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@Composable
fun ChatMessages(
    modifier: Modifier = Modifier,
    isCreditOver: Boolean,
    messages: List<MessageUi>,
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

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            reverseLayout = true,
            state = listState,
        ) {
            itemsIndexed(
                items = messages,
                key = { _, item -> item.id },
                contentType = { _, item -> item.role }
            ) { index, message ->

                // Remember the calculation based on adjacent items
                val showDateHeader = remember(messages.size, index, message.date) {
                    val nextMessageTimestamp = messages.getOrNull(index + 1)?.date
                    index == messages.lastIndex || nextMessageTimestamp == null || !isSameDay(message.date.toLong(), nextMessageTimestamp.toLong())
                }

                // Determine if it's the visually last assistant message (newest in reversed list)
                val isNewestMessage = index == 0
                val isAssistantRole = message.role == MessageType.ASSISTANT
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
                    DateHeader(timestamp = message.date.toLong())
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
    message: MessageUi,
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
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(id = message.icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))

        if (!isCreditOver && isLastAndAssistantMessage && !message.read) {  // The credit is valid, this is the latest assistant message, and it hasn't been read yet. It should either complete the animation or navigate to another screen where it gets marked as read.
            AnimationTypewriter(
                text = message.content,
                onAnimationFinished = { onAssistantMessageAnimationIsOver(message.id) },
                modifier = Modifier.weight(1f),
                animationType = { visible, content ->
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioHighBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    ) { content() }
                }
            )
        } else {
            GeneralMessage(
                id = message.id,
                content = message.content,
                timestamp = message.date.toLong(),
                role = message.role,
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

private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    if (timestamp1 <= 0 || timestamp2 <= 0) return false
    try {
        val date1 = Instant.ofEpochMilli(timestamp1).atZone(ZoneId.systemDefault()).toLocalDate()
        val date2 = Instant.ofEpochMilli(timestamp2).atZone(ZoneId.systemDefault()).toLocalDate()
        return date1 == date2
    } catch (e: Exception) {
        return false
    }
}

@Preview(showBackground = true)
@Composable
fun ChatMessagesPreview() {
    MedicineAITheme {
        val messages = listOf(
            MessageUi(
                id = 1,
                content = "Hello, how can I help you?",
                date = System.currentTimeMillis().toString(),
                role = MessageType.ASSISTANT,
                icon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                failed = false,
                read = false
            ),
            MessageUi(
                id = 2,
                content = "I need some information.",
                date = System.currentTimeMillis().toString(),
                role = MessageType.USER,
                icon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                failed = false,
                read = false
            ),
        )

        ChatMessages(
            isCreditOver = false,
            messages = messages.asReversed(),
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