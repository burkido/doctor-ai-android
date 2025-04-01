package com.burkido.chat.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.chat.domain.Message
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.skydoves.cloudy.cloudy
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.Instant
import java.time.ZoneId

@Composable
fun ChatMessages(
    modifier: Modifier = Modifier,
    isCreditOver: Boolean,
    messages: List<Message>,
    selectedMessageIds: Set<Long>,
    listState: LazyListState,
    onToggleSelection: (Long) -> Unit,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: (Long, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val jumpThreshold = with(LocalDensity.current) { JumpToBottomThreshold.toPx() }

    val jumpToBottomButtonEnabled by remember {
        derivedStateOf { listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset > jumpThreshold }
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
                key = { _, item -> item.timestamp },
            ) { index, message ->
                val showDateHeader = index == messages.lastIndex || !isSameDay(message.timestamp, messages[index + 1].timestamp)

                MessageItem(
                    message = message,
                    isSelected = selectedMessageIds.contains(message.timestamp),
                    isCreditOver = isCreditOver,
                    isLastAndAssistantMessage = message.role == "assistant" && message.timestamp == messages.reversed().last().timestamp,
                    listState = listState,
                    onLongClick = { onToggleSelection(message.timestamp) },
                    onClick = {
                        if (selectedMessageIds.isNotEmpty()) {  // just runs if switched to selection mode
                            onToggleSelection(message.timestamp)
                        }
                    },
                    onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                    onWatchAdsClick = onWatchAdsClick,
                    onRefreshClick = onRefreshClick,
                )

                if (showDateHeader) DateHeader(timestamp = message.timestamp)
            }
        }
        JumpToBottom(
            enabled = jumpToBottomButtonEnabled,
            onClicked = { scope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageItem(
    message: Message,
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
    val textModifier = if (isCreditOver) Modifier.cloudy() else Modifier

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = { onLongClick() }
            )
            .background(
                color = if (isSelected)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small
            )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (message.role == "assistant") {
                MedicineAILogo(modifier = Modifier.align(Alignment.Top))
            } else {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "User profile",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.Top)
                )
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))

            Timber.d("TESTT should run typewriter: ${!isCreditOver && isLastAndAssistantMessage && !message.isRead}")
            Timber.d("TESTT !isCreditOver: ${!isCreditOver} isLastAndAssistantMessage: $isLastAndAssistantMessage !message.isRead: ${!message.isRead}")
            if (!isCreditOver && isLastAndAssistantMessage && !message.isRead) {
                TypewriterText(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    onFinished = { onAssistantMessageAnimationIsOver(message.id) },
                    modifier = textModifier.weight(1f),
                    listState = listState
                )
            } else {
                GeneralMessage(
                    id = message.id,
                    content = message.content,
                    timestamp = message.timestamp,
                    failed = message.failed,
                    isCreditOver = isCreditOver,
                    isLastAndSystemMessage = isLastAndAssistantMessage,
                    onRefreshClick = onRefreshClick,
                    onWatchAdsClick = onWatchAdsClick
                )
            }
        }
    }
}

private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    val date1 = Instant.ofEpochMilli(timestamp1).atZone(ZoneId.systemDefault()).toLocalDate()
    val date2 = Instant.ofEpochMilli(timestamp2).atZone(ZoneId.systemDefault()).toLocalDate()
    return date1 == date2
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
            Message(content = "Hi", timestamp = System.currentTimeMillis() - 4, role = "user"),
            Message(
                content = "Hello! How can I help you today?",
                timestamp = System.currentTimeMillis() - 3,
                role = "assistant"
            ),
            Message(
                content = "I have a back pain. What should I do?",
                timestamp = System.currentTimeMillis() - 2,
                role = "user"
            ),
            Message(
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