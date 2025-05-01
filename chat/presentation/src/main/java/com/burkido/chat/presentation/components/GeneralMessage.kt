package com.burkido.chat.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.burkido.chat.presentation.type.MessageType
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.conditional
import com.medicineai.chat.presentation.R
import com.skydoves.cloudy.cloudy
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

@Composable
fun GeneralMessage(
    id: Long,
    content: String,
    timestamp: Long,
    role: MessageType,
    failed: Boolean,
    isCreditSufficient: Boolean,
    isLastAssistantMessage: Boolean,
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    onRefreshClick: (Long, String) -> Unit,
    onWatchAdsClick: () -> Unit,
) {
    val formattedTime = remember(timestamp) {
        try {
            Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(timeFormatter)
        } catch (e: Exception) {
            ""
        }
    }

    val textColor = when {
        failed -> MaterialTheme.colorScheme.error
        role == MessageType.ASSISTANT -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (searchQuery.isNotBlank() && content.contains(searchQuery, ignoreCase = true)) {
                HighlightedText(
                    text = content,
                    searchQuery = searchQuery,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MaterialTheme.spacing.small)
                        .conditional(
                            condition = !isCreditSufficient && isLastAssistantMessage,
                            ifTrue = {
                                cloudy(radius = 20)
                                    .clip(MaterialTheme.shapes.small)
                            },
                        )
                )
            } else {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MaterialTheme.spacing.small)
                        .conditional(
                            condition = !isCreditSufficient && isLastAssistantMessage,
                            ifTrue = {
                                cloudy(radius = 20)
                                    .clip(MaterialTheme.shapes.small)
                            },
                        ),
                    color = textColor
                )
            }
            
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
                    .fillMaxWidth()
                    .align(Alignment.Start)
                    .clickable { onRefreshClick(id, content) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.cd_retry),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                Text(
                    text = stringResource(R.string.sending_message_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        // Show "Watch Ad" prompt if credits are over for the last assistant message
        if (!isCreditSufficient && isLastAssistantMessage) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onWatchAdsClick),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AdIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(MaterialTheme.spacing.medium)
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                Text(
                    text = stringResource(R.string.blur_message_ad_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                Icon(
                    imageVector = AdIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}