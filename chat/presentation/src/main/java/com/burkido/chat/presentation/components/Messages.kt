package com.burkido.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.chat.domain.Source
import com.burkido.chat.presentation.AssistantMessageUi
import com.burkido.chat.presentation.MessageType
import com.burkido.chat.presentation.MessageUi
import com.burkido.chat.presentation.SourceUi
import com.burkido.chat.presentation.UserMessageUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

@Composable
fun ChatMessages(
    modifier: Modifier = Modifier,
    isCreditOver: Boolean,
    messages: List<MessageUi>,
    selectedMessageIds: Set<Long>,
    listState: LazyListState,
    onToggleSelection: (Long) -> Unit,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onWatchAdsClick: () -> Unit,
    onRefreshClick: (Long, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val jumpThresholdPx = with(LocalDensity.current) { JumpToBottomThreshold.toPx() }

    // derivedStateOf is good for optimizing state reads based on other state (listState)
    val jumpToBottomButtonEnabled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > jumpThresholdPx
        }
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
                key = { _, item -> item.id },
                contentType = { _, item -> item.role }
            ) { index, message ->

                // Remember the calculation based on adjacent items
                val showDateHeader = remember(messages.size, index, message.date) {
                    val nextMessageTimestamp = messages.getOrNull(index + 1)?.date
                    index == messages.lastIndex || nextMessageTimestamp == null || !isSameDay(
                        message.date.toLong(),
                        nextMessageTimestamp.toLong()
                    )
                }

                // Determine if it's the visually last assistant message (newest in reversed list)
                val isNewestMessage = index == 0
                val isAssistantRole = message.role == MessageType.ASSISTANT
                val isLastAndAssistantMessage = isNewestMessage && isAssistantRole

                MessageItem(
                    message = message,
                    isSelected = selectedMessageIds.contains(message.id),
                    isCreditOver = isCreditOver,
                    isLastAndAssistantMessage = isLastAndAssistantMessage,
                    listState = listState,
                    onLongClick = { onToggleSelection(message.id) },
                    onClick = {
                        // Only trigger toggle if already in selection mode
                        if (selectedMessageIds.isNotEmpty()) {
                            onToggleSelection(message.id)
                        }
                    },
                    onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                    onWatchAdsClick = onWatchAdsClick,
                    onRefreshClick = onRefreshClick,
                )

                if (showDateHeader) {
                    DateHeader(timestamp = message.date.toLong())
                }
            }
        }

        JumpToBottom(
            enabled = jumpToBottomButtonEnabled,
            onClicked = { scope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = MaterialTheme.spacing.medium)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageItem(
    message: MessageUi,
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
    val backgroundModifier = if (isSelected) {
        Modifier.background(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            shape = MaterialTheme.shapes.small
        )
    } else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(backgroundModifier)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small
            ),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(id = message.icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))

        Column(modifier = Modifier.weight(1f)) {
            if (!isCreditOver && isLastAndAssistantMessage && !message.read) {
                TypewriterEffect(
                    text = message.content,
                    onAnimationFinished = { onAssistantMessageAnimationIsOver(message.id) }
                )
            } else {
                GeneralMessage(
                    id = message.id,
                    content = message.content,
                    timestamp = message.date.toLong(),
                    role = message.role,
                    failed = message.failed,
                    isCreditOver = isCreditOver,
                    isLastAssistantMessage = isLastAndAssistantMessage,
                    onRefreshClick = onRefreshClick,
                    onWatchAdsClick = onWatchAdsClick
                )
            }

            // Display sources with animation for assistant messages
            if (message is AssistantMessageUi && message.sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                // Section title with icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = MaterialTheme.spacing.extraSmall)
                ) {
                    Icon(
                        imageVector = SourceIcon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                    Text(
                        text = stringResource(R.string.sources),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                AnimatedSourcesDisplay(sources = message.sources)
            }
        }
    }
}

@Composable
fun AnimatedSourcesDisplay(sources: List<SourceUi>) {
    var expandedSourceIndex by remember { mutableStateOf<Int?>(null) }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        contentPadding = PaddingValues(vertical = MaterialTheme.spacing.extraSmall)
    ) {
        itemsIndexed(sources) { index, source ->
            SourceCard(
                source = source,
                isExpanded = expandedSourceIndex == index,
                onClick = {
                    expandedSourceIndex = if (expandedSourceIndex == index) null else index
                }
            )
        }
    }
}

@Composable
fun SourceCard(
    source: SourceUi,
    isExpanded: Boolean,
    onClick: () -> Unit
) {

    val cardWidth by animateDpAsState(
        targetValue = if (isExpanded) 240.dp else 160.dp,
        label = "cardWidth"
    )

    val cardAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 0.9f else 0.7f,
        label = "cardAlpha"
    )

    val rotationDegrees by animateFloatAsState(
        targetValue = if (isExpanded) 0f else -2f,
        label = "rotation"
    )

    Card(
        modifier = Modifier
            .width(cardWidth)
            .graphicsLayer {
                rotationZ = rotationDegrees
                alpha = cardAlpha
            }
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier
                .padding(MaterialTheme.spacing.medium)
                .fillMaxSize()
        ) {
            val progressAnimation by animateFloatAsState(
                targetValue = source.similarityPercentage.toFloat() / 100f,
                label = "progressAnimation"
            )

            LinearProgressIndicator(
                progress = { progressAnimation },
                color = when {
                    source.similarityPercentage > 80 -> Color(0xFF4CAF50) // Green
                    source.similarityPercentage > 50 -> Color(0xFFFFC107) // Amber
                    else -> Color(0xFFFF5722) // Deep Orange
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(MaterialTheme.spacing.extraSmall)
                    .clip(MaterialTheme.shapes.small)
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            Text(
                text = source.bookTitle,
                style = MaterialTheme.typography.titleSmall,
                maxLines = if (isExpanded) 3 else 1,
                overflow = TextOverflow.Ellipsis
            )

            // Authors with animation
            if (isExpanded) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
                        Text(
                            text = "by ${source.authors}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                        // Similarity badge
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(
                                    horizontal = MaterialTheme.spacing.small,
                                    vertical = MaterialTheme.spacing.extraSmall
                                )
                        ) {
                            Text(
                                text = "${source.similarityPercentage}% Match",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
                Text(
                    text = source.authors,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    if (timestamp1 <= 0 || timestamp2 <= 0) return false
    try {
        val date1 = Instant.ofEpochMilli(timestamp1).atZone(ZoneId.systemDefault()).toLocalDate()
        val date2 = Instant.ofEpochMilli(timestamp2).atZone(ZoneId.systemDefault()).toLocalDate()
        return date1 == date2
    } catch (e: Exception) {
        return false
    }
}

@Preview(showBackground = true)
@Composable
fun ChatMessagesPreview() {
    MedicineAITheme {
        val messages: List<MessageUi> = listOf(
            UserMessageUi(
                id = 1,
                content = "Hello!",
                date = "1633036800000",
                icon = R.drawable.ic_baseline_person_24,
                failed = false,
                read = true
            ),
            AssistantMessageUi(
                id = 2,
                content = "Hi there! How can I help you today?",
                date = "1633036860001",
                icon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                failed = false,
                read = true,
                sources = emptyList()
            ),
            UserMessageUi(
                id = 3,
                content = "I need some information about your services.",
                date = "1633036920002",
                icon = R.drawable.ic_baseline_person_24,
                failed = false,
                read = true
            ),
            AssistantMessageUi(
                id = 4,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                date = "1633036980003",
                icon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                failed = false,
                read = false,
                sources = emptyList()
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