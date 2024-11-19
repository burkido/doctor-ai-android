package com.burkido.chat.presentation.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun ChatMessages(messages: List<Message>) {
    LazyColumn {
        items(
            items = messages,
            key = { item -> item.id },
        ) { item ->
            MessageItem(message = item)
        }
    }
}

@Composable
fun MessageItem(message: Message) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (message.isSystem) {
            MedicineAILogo()
        } else {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = "User profile",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        val isLastAndSystemMessage = message.isSystem && message.id == messages.last().id
        if (isLastAndSystemMessage) {
            TypewriterText(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(MaterialTheme.spacing.medium),
                onFinished = {
                    Log.d("ChatScreen", "Typewriter effect finished")
                }
            )
        } else {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(MaterialTheme.spacing.medium)
            )
        }
    }
}

data class Message(val id: Int, val content: String, val isSystem: Boolean)

val messages = listOf(
    Message(1, "Hi", false),
    Message(2, "Hi! How can I help you today", true),
    Message(3, "I have a backpain what should I do I am sitting on my computer all day long", false)
)