package com.burkido.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.chat.domain.Message
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.skydoves.cloudy.cloudy
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@Composable
fun ChatMessages(
    isCreditOver: Boolean,
    messages: List<Message>,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = messages.lastIndex,
        initialFirstVisibleItemScrollOffset = messages.lastIndex
    )
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            state = listState,
        ) {
            itemsIndexed(
                items = messages,
                key = { _, item -> item.timestamp },
            ) { index, message ->
                val showDateHeader = index == 0 || !isSameDay(message.timestamp, messages[index - 1].timestamp)

                if (showDateHeader) { DateHeader(timestamp = message.timestamp) }

                MessageItem(
                    message = message,
                    isCreditOver = isCreditOver,
                    isLastAndSystemMessage = message.role == "assistant" && message.timestamp == messages.last().timestamp,
                    listState = listState,
                    onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                    onWatchAdsClick = onWatchAdsClick,
                    onRefreshClick = onRefreshClick,
                )
            }
        }
        // Jump to bottom button shows up when user scrolls past a threshold.
        // Convert to pixels:
        val jumpThreshold = with(LocalDensity.current) {
            8.dp.toPx()
        }
        // Show scroll button when not at the latest message
        val showScrollButton by remember {
            derivedStateOf {
                listState.firstVisibleItemScrollOffset > jumpThreshold
            }
        }

        AnimatedVisibility(
            visible = showScrollButton,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        listState.animateScrollToItem(messages.lastIndex)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Scroll to latest message"
                )
            }
        }
    }
}

@Composable
private fun MessageItem(
    message: Message,
    isCreditOver: Boolean,
    isLastAndSystemMessage: Boolean,
    listState: LazyListState,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: () -> Unit,
) {
    val textModifier = if (isCreditOver) Modifier.cloudy() else Modifier

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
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
            if (!isCreditOver && isLastAndSystemMessage && !message.isRead) {
//                TypewriterTextEffect2(text = message.content) { displayedText ->
//                    AnimatedLetter(
//                        char = displayedText,
//                        isVisible = true,
//                        style = MaterialTheme.typography.bodyMedium,
//                        color = MaterialTheme.colorScheme.primary
//                    )
//                }
//                Text(
//                    text = message.content,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.primary,
//                    modifier = textModifier.weight(1f)
//                )
                TypewriterText(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    onFinished = {
                        onAssistantMessageAnimationIsOver(message.timestamp)

                    },
                    modifier = textModifier.weight(1f),
                    listState = listState
                )
            } else {
                GeneralMessage(
                    content = message.content,
                    timestamp = message.timestamp,
                    failed = message.failed,
                    isCreditOver = isCreditOver,
                    isLastAndSystemMessage = isLastAndSystemMessage,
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
            onAssistantMessageAnimationIsOver = {},
            onWatchAdsClick = {},
            onRefreshClick = {}
        )
    }
}