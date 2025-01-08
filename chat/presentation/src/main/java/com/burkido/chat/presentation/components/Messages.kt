package com.burkido.chat.presentation.components

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.burkido.core.model.data.chat.Message
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.spacing
import com.skydoves.cloudy.cloudy

@Composable
fun ChatMessages(
    isCreditOver: Boolean,
    messages: List<Message>,
    onAssistantMessageAnimationIsOver: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        items(
            items = messages,
            key = { item -> item.timestamp },
        ) { item ->
            MessageItem(
                message = item,
                isCreditOver = isCreditOver,
                isLastAndSystemMessage = item.role == "assistant" && item.timestamp == messages.last().timestamp,
                onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                onWatchAdsClick = {}
            )
        }
    }
}

@Composable
fun MessageItem(
    message: Message,
    isCreditOver: Boolean,
    isLastAndSystemMessage: Boolean,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit
) {
    val textModifier = if (isCreditOver) Modifier.cloudy() else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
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

        if (!isCreditOver && isLastAndSystemMessage ) {
            // Show Typewriter effect only if credits are not over and it is the last system message and not read
            TypewriterText(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                onFinished = {
                    onAssistantMessageAnimationIsOver(message.timestamp)
                    Log.d("ChatScreen", "Typewriter effect finished")
                },
                modifier = textModifier.weight(1f)
            )
        } else {
            // Show plain text for all other cases (including when credits are over)
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = textModifier.weight(1f)
            )
        }
    }

    // Add "Watch Ads" content below if credits are over
    if (isCreditOver) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onWatchAdsClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = BoltIcon, // Replace with desired icon
                contentDescription = "Watch Ads",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Watch an ad to display the message.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
            Icon(
                imageVector = BoltIcon, // Replace with desired icon
                contentDescription = "Watch Ads",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}


//
//data class Message(
//    val id: Int,
//    val content: String,
//    val isSystem: Boolean,
//    val creditOver: Boolean
//)

//val messages = listOf(
//    Message(
//        id = 1,
//        content = "Hi",
//        isSystem = false,
//        creditOver = false
//    ),
//    Message(
//        id = 2,
//        content = "Hi! How can I help you today",
//        isSystem = true,
//        creditOver = false
//    ),
//    Message(
//        3,
//        "I have a backpain what should I do I am sitting on my computer all day long",
//        isSystem = false,
//        creditOver = false,
//    ),
//    Message(
//        id = 4,
//        content = "Do exercises, take breaks every 30 minutes and stretch in each 1 hour. If the pain persists, consult a doctor",
//        isSystem = true,
//        creditOver = false
//    ),
//    Message(
//        5,
//        "What about exercises?",
//        isSystem = false,
//        creditOver = false,
//    ),
//    Message(
//        6,
//        "You can do yoga, pilates, gym or simple stretching exercises. You can find some exercises on our website",
//        isSystem = true,
//        creditOver = true,
//    ),
//)