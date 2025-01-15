package com.burkido.chat.presentation.components

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.core.model.data.chat.Message
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R
import com.skydoves.cloudy.cloudy
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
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
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val processedDates = remember { mutableSetOf<String>() }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        state = listState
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
                onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                onWatchAdsClick = onWatchAdsClick,
                onRefreshClick = onRefreshClick
            )
        }
    }
}

@Composable
private fun DateHeader(timestamp: Long) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            val text = if (isToday(timestamp)) {
                stringResource(R.string.today)
            } else {
                SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                    .format(Date(timestamp))
            }

            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

private fun isToday(timestamp: Long): Boolean {
    val today = Calendar.getInstance()
    val messageDate = Calendar.getInstance().apply { timeInMillis = timestamp }

    return today.get(Calendar.YEAR) == messageDate.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == messageDate.get(Calendar.DAY_OF_YEAR)
}

@Composable
private fun MessageItem(
    message: Message,
    isCreditOver: Boolean,
    isLastAndSystemMessage: Boolean,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: () -> Unit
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
                // Display Typewriter effect only if credits are not over, it is the last system message and not read
                TypewriterText(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    onFinished = {
                        onAssistantMessageAnimationIsOver(message.timestamp)
                    },
                    modifier = textModifier.weight(1f)
                )
            } else {
                // Display text for all other cases (including when credits are over)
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

@Composable
fun GeneralMessage(
    content: String,
    timestamp: Long,
    failed: Boolean,
    isCreditOver: Boolean,
    isLastAndSystemMessage: Boolean,
    onRefreshClick: () -> Unit,
    onWatchAdsClick: () -> Unit
) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val formattedTime = timeFormat.format(Date(timestamp))

    Column(
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .conditional(
                        condition = isCreditOver && isLastAndSystemMessage,
                        ifTrue = { cloudy() },
                    ),
                color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }

        if (failed) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            Row(
                modifier = Modifier
                    .align(Alignment.Start)
                    .clickable { onRefreshClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Retry",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Red
                )
                Text(
                    text = "Message failed to send. Tap to retry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        // Add "Watch Ads" content below if credits are over
        if (isCreditOver && isLastAndSystemMessage) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onWatchAdsClick),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = BoltIcon, // Replace with desired icon
                    contentDescription = stringResource(R.string.cd_click_to_display_the_message_it_will_show_you_an_ad_and_add_credit),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.blur_message_ad_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                Icon(
                    imageVector = BoltIcon, // Replace with desired icon
                    contentDescription = stringResource(R.string.cd_click_to_display_the_message_it_will_show_you_an_ad_and_add_credit),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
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