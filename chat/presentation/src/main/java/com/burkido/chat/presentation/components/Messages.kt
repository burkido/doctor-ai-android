package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.core.model.data.chat.Message
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.skydoves.cloudy.cloudy
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatMessages(
    isCreditOver: Boolean,
    messages: List<Message>,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = messages.lastIndex)

    val processedDates = remember { mutableSetOf<String>() }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        state = listState,
    ) {
        items(
            items = messages,
            key = { item -> item.timestamp },
        ) { message ->
            val dateString = remember(message.timestamp) {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(Date(message.timestamp))
            }

            val shouldShowDate = remember(dateString) {
                val isNewDate = !processedDates.contains(dateString)
                if (isNewDate) processedDates.add(dateString)
                isNewDate
            }

            if (shouldShowDate) {
                DateHeader(timestamp = message.timestamp)
            }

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