package com.burkido.chat.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.chat.presentation.type.MessageType
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.conditional
import com.halilibo.richtext.commonmark.CommonmarkAstNodeParser
import com.halilibo.richtext.markdown.BasicMarkdown
import com.halilibo.richtext.ui.material3.RichText
import com.medicineai.chat.presentation.R
import com.skydoves.cloudy.cloudy
import kotlinx.coroutines.delay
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
    remainingCredit: Short,
    isLastAssistantMessage: Boolean,
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    onRefreshClick: (Long, String) -> Unit,
    onWatchAdsClick: (Long) -> Unit,
    onUseCreditToDisplayMessageClick: (Long) -> Unit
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
                RichText(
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
                ) {
                    val parser = remember { CommonmarkAstNodeParser() }
                    val astNode = remember(parser) {
                        parser.parse(content)
                    }
                    BasicMarkdown(astNode)
                }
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

        // Display "Watch Ad" prompt if credits are over for the last assistant message
        if (!isCreditSufficient && isLastAssistantMessage) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(MaterialTheme.spacing.small)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(MaterialTheme.spacing.extraSmall))
                ) {
                    var animateBolt by remember { mutableStateOf(false) }

                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(1000)
                            animateBolt = true
                            delay(100)
                            animateBolt = false
                        }
                    }

                    val boltScale by animateFloatAsState(
                        targetValue = if (animateBolt) 1.7f else 1f,
                        animationSpec = tween(
                            durationMillis = 300,
                            easing = FastOutSlowInEasing
                        ),
                        label = "boltScale"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = { onWatchAdsClick(id) })
                            .padding(MaterialTheme.spacing.small),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AdIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(boltScale)
                        )
                        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
                        Text(
                            text = stringResource(R.string.blur_message_ad_title),
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = AdIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(boltScale)
                        )
                    }
                }
                if (remainingCredit > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = MaterialTheme.spacing.extraSmall),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = { onUseCreditToDisplayMessageClick(id) })
                            .padding(MaterialTheme.spacing.small),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = BoltIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.display_msg_with_credit, remainingCredit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = BoltIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewGeneralMessage() {
    MedicineAITheme {
        GeneralMessage(
            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            id = 1L,
            content = """
            # Hello World!
            
            This is a **test message** with *markdown support*!
            
            - Item 1
            - Item 2
            - Item 3
            
            Here's some `inline code` and a [link](https://example.com).
            """.trimIndent(),
            timestamp = System.currentTimeMillis(),
            role = MessageType.ASSISTANT,
            failed = false,
            isCreditSufficient = true,
            remainingCredit = 2,
            isLastAssistantMessage = true,
            onRefreshClick = { _, _ -> },
            onWatchAdsClick = {},
            onUseCreditToDisplayMessageClick = {}
        )
    }
}