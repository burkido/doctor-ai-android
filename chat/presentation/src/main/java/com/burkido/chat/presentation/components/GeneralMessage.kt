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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R
import com.skydoves.cloudy.cloudy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GeneralMessage(
    id: Long,
    content: String,
    timestamp: Long,
    failed: Boolean,
    isCreditOver: Boolean,
    isLastAndSystemMessage: Boolean,
    onRefreshClick: (Long, String) -> Unit,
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
                    .clickable { onRefreshClick(id, content) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Retry",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Red
                )
                Text(
                    text = stringResource(R.string.sending_message_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = MaterialTheme.spacing.extraSmall)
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