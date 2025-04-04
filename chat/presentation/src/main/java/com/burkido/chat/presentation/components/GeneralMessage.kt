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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R
import com.skydoves.cloudy.cloudy
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Remember the formatter to avoid recreation. Use java.time
// Consider locale if needed: .withLocale(Locale.getDefault())
val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

@Composable
fun GeneralMessage(
    id: Long,
    content: String,
    timestamp: Long,
    failed: Boolean,
    isCreditOver: Boolean,
    isLastAssistantMessage: Boolean, // Renamed for clarity from original 'isLastAndAssistantMessage'
    modifier: Modifier = Modifier, // Allow passing modifier from parent
    onRefreshClick: (Long, String) -> Unit, // Use stable lambdas
    onWatchAdsClick: () -> Unit
) {
    // Format time using the remembered formatter
    val formattedTime = remember(timestamp) {
        try {
            Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(timeFormatter)
        } catch (e: Exception) {
            "" // Handle invalid timestamp gracefully
        }
    }

    // Determine text color based on state
    val textColor = when {
        failed -> MaterialTheme.colorScheme.error
        // Use primary color for assistant message *only* if needed, otherwise default
        // isLastAssistantMessage -> MaterialTheme.colorScheme.primary
        else -> LocalContentColor.current // Use default content color
    }


    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Top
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
                    .padding(end = MaterialTheme.spacing.small)
                    .conditional(
                        condition = isCreditOver && isLastAssistantMessage,
                        ifTrue = { cloudy() },
                    ),
                color = textColor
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
                    .clickable { onRefreshClick(id, content) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.cd_retry), // Use standard retry string if possible
                    modifier = Modifier.size(20.dp), // Smaller icon
                    tint = MaterialTheme.colorScheme.error // Use error color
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
        if (isCreditOver && isLastAssistantMessage) {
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
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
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