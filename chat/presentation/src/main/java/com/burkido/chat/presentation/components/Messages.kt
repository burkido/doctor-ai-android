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
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.chat.presentation.AssistantMessageUi
import com.burkido.chat.presentation.MessageUi
import com.burkido.chat.presentation.SourceUi
import com.burkido.chat.presentation.UserMessageUi
import com.burkido.chat.presentation.type.MessageType
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

/**
 * Main chat messages container that displays all messages in a conversation.
 *
 * @param modifier The modifier to be applied to the container
 * @param isCreditSufficient Whether the user has run out of credits
 * @param messages List of message UI models to display
 * @param selectedMessageIds Set of selected message IDs for multi-selection mode
 * @param listState State object for the lazy list
 * @param searchQuery Current search query to highlight in messages
 * @param searchResultIds List of messages that match the search query
 * @param currentSearchResultIndex Index of the currently selected search result
 * @param onToggleSelection Callback when a message selection is toggled
 * @param onAssistantMessageAnimationIsOver Callback when typing animation completes
 * @param onWatchAdsClick Callback when user clicks to watch ads
 * @param onRefreshClick Callback when user clicks to refresh a message
 * @param onJumpToBottomClick Callback when user clicks the jump to bottom button
 */
@Composable
fun ChatMessages(
    modifier: Modifier = Modifier,
    isCreditSufficient: Boolean,
    remainingCredit: Short,
    messages: List<MessageUi>,
    selectedMessageIds: Set<Long>,
    searchResultIds: List<Long> = emptyList(),
    listState: LazyListState,
    searchQuery: String = "",
    currentSearchResultIndex: Int = -1,
    currentSearchResultMessagePosition: Int = -1,
    onToggleSelection: (Long) -> Unit,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onRefreshClick: (Long, String) -> Unit,
    onWatchAdsClick: (Long) -> Unit,
    onUseCreditToDisplayMessageClick: (Long) -> Unit,
    onJumpToBottomClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentResultId = remember(currentSearchResultIndex, searchResultIds) {
        if (currentSearchResultIndex >= 0) searchResultIds.getOrNull(currentSearchResultIndex) else null
    }

    val jumpThresholdPx = with(LocalDensity.current) { JumpToBottomThreshold.toPx() }

    val jumpToBottomButtonEnabled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > jumpThresholdPx
        }
    }

    LaunchedEffect(messages) {
        if (messages.isNotEmpty() && listState.firstVisibleItemIndex < 2) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(currentSearchResultIndex) {
        if (currentSearchResultMessagePosition >= 0) {
            listState.animateScrollToItem(currentSearchResultMessagePosition)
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
                val showDateHeader = shouldShowDateHeader(messages, index)
                val isNewestMessage = index == 0
                val isAssistantRole = message.role == MessageType.ASSISTANT
                val isLastAndAssistantMessage = isNewestMessage && isAssistantRole
                val isCurrentSearchResult = message.id == currentResultId

                MessageItem(
                    message = message,
                    isSelected = selectedMessageIds.contains(message.id),
                    isCurrentSearchResult = isCurrentSearchResult,
                    searchQuery = searchQuery,
                    isCreditSufficient = isCreditSufficient,
                    remainingCredit = remainingCredit,
                    isLastAndAssistantMessage = isLastAndAssistantMessage,
                    onLongClick = { onToggleSelection(message.id) },
                    onClick = {
                        // Only trigger toggle if already in selection mode
                        if (selectedMessageIds.isNotEmpty()) {
                            onToggleSelection(message.id)
                        }
                    },
                    onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
                    onRefreshClick = onRefreshClick,
                    onWatchAdsClick = onWatchAdsClick,
                    onUseCreditToDisplayMessageClick = onUseCreditToDisplayMessageClick
                )

                if (showDateHeader) {
                    DateHeader(timestamp = message.date.toLong())
                }
            }
        }

        JumpToBottom(
            enabled = jumpToBottomButtonEnabled,
            onClicked = {
                scope.launch { listState.animateScrollToItem(0) }
                onJumpToBottomClick()
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = MaterialTheme.spacing.medium)
        )
    }
}

/**
 * Determines if a date header should be shown above a message based on its position and date.
 */
@Composable
private fun shouldShowDateHeader(messages: List<MessageUi>, index: Int): Boolean {
    val message = messages[index]
    val nextMessageTimestamp = messages.getOrNull(index + 1)?.date

    return remember(messages.size, index, message.date) {
        index == messages.lastIndex || nextMessageTimestamp == null || !isSameDay(
            message.date.toLong(),
            nextMessageTimestamp.toLong()
        )
    }
}

/**
 * Individual message item that can be selected, displays content differently based on message type.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageItem(
    message: MessageUi,
    isSelected: Boolean,
    isCurrentSearchResult: Boolean,
    searchQuery: String,
    isCreditSufficient: Boolean,
    remainingCredit: Short,
    isLastAndAssistantMessage: Boolean,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onRefreshClick: (Long, String) -> Unit,
    onWatchAdsClick: (Long) -> Unit,
    onUseCreditToDisplayMessageClick: (Long) -> Unit
) {
    val backgroundModifier = if (isSelected || isCurrentSearchResult) {
        Modifier.background(
            color = if (isCurrentSearchResult) MaterialTheme.colorScheme.secondaryContainer.copy(
                alpha = 0.3f
            )
            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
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
        MessageIcon(iconResId = message.icon)
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
        MessageContent(
            message = message,
            searchQuery = searchQuery,
            isCreditSufficient = isCreditSufficient,
            remainingCredit = remainingCredit,
            isLastAndAssistantMessage = isLastAndAssistantMessage,
            onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
            onRefreshClick = onRefreshClick,
            onWatchAdsClick = onWatchAdsClick,
            onUseCreditToDisplayMessageClick = onUseCreditToDisplayMessageClick
        )
    }
}

/**
 * Displays the message icon.
 */
@Composable
private fun MessageIcon(iconResId: Int) {
    Box(
        modifier = Modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(id = iconResId),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

/**
 * Displays the message content including the text and sources.
 */
@Composable
private fun RowScope.MessageContent(
    message: MessageUi,
    searchQuery: String,
    isCreditSufficient: Boolean,
    remainingCredit: Short,
    isLastAndAssistantMessage: Boolean,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onRefreshClick: (Long, String) -> Unit,
    onWatchAdsClick: (Long) -> Unit,
    onUseCreditToDisplayMessageClick: (Long) -> Unit
) {
    Column(modifier = Modifier.weight(1f)) {
        MessageText(
            message = message,
            searchQuery = searchQuery,
            isCreditSufficient = isCreditSufficient,
            remainingCredit = remainingCredit,
            isLastAndAssistantMessage = isLastAndAssistantMessage,
            onAssistantMessageAnimationIsOver = onAssistantMessageAnimationIsOver,
            onRefreshClick = onRefreshClick,
            onWatchAdsClick = onWatchAdsClick,
            onUseCreditToDisplayMessageClick = onUseCreditToDisplayMessageClick
        )

        if (message is AssistantMessageUi && message.sources.isNotEmpty()) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            SourcesSection(sources = message.sources)
        }
    }
}

/**
 * Displays the message text content, using typewriter effect for last assistant message if applicable.
 */
@Composable
private fun MessageText(
    message: MessageUi,
    searchQuery: String,
    isCreditSufficient: Boolean,
    remainingCredit: Short,
    isLastAndAssistantMessage: Boolean,
    onAssistantMessageAnimationIsOver: (Long) -> Unit,
    onRefreshClick: (Long, String) -> Unit,
    onWatchAdsClick: (Long) -> Unit,
    onUseCreditToDisplayMessageClick: (Long) -> Unit
) {
    if (isCreditSufficient && isLastAndAssistantMessage && !message.read) {
//        TypewriterMarkdownEffect(
//            text = message.content,
//            onAnimationFinished = { onAssistantMessageAnimationIsOver(message.id) }
//        )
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
            isCreditSufficient = isCreditSufficient,
            remainingCredit = remainingCredit,
            isLastAssistantMessage = isLastAndAssistantMessage,
            searchQuery = searchQuery,
            onRefreshClick = onRefreshClick,
            onWatchAdsClick = onWatchAdsClick,
            onUseCreditToDisplayMessageClick = onUseCreditToDisplayMessageClick
        )
    }
}

/**
 * Displays the sources section header and list of sources.
 */
@Composable
private fun SourcesSection(sources: List<SourceUi>) {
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

    AnimatedSourcesDisplay(sources = sources)
}

/**
 * Displays a horizontally scrollable list of sources with animation effects.
 */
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

/**
 * An interactive card that displays source information with animations for expanded state.
 */
@Composable
fun SourceCard(
    source: SourceUi,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val cardWidth by animateDpAsState(
        targetValue = if (isExpanded) 280.dp else 160.dp,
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
        SourceCardContent(source, isExpanded)
    }
}

/**
 * Content of the source card.
 */
@Composable
private fun SourceCardContent(source: SourceUi, isExpanded: Boolean) {
    Column(
        modifier = Modifier
            .padding(MaterialTheme.spacing.medium)
            .fillMaxSize()
    ) {
        val progressAnimation by animateFloatAsState(
            targetValue = source.similarityPercentage.toFloat() / 100f,
            label = "progressAnimation"
        )

        SimilarityProgressBar(progressAnimation, source.similarityPercentage)

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

        Text(
            text = source.bookTitle,
            style = MaterialTheme.typography.titleSmall,
            maxLines = if (isExpanded) 5 else 1,
            overflow = TextOverflow.Ellipsis
        )

        if (isExpanded) {
            ExpandedSourceDetails(source)
        } else {
            CollapsedSourceAuthor(source.authors)
        }
    }
}

/**
 * Progress bar showing similarity score.
 */
@Composable
private fun SimilarityProgressBar(progressValue: Float, similarityPercentage: Double) {
    LinearProgressIndicator(
        progress = { progressValue },
        color = getSimilarityColor(similarityPercentage),
        modifier = Modifier
            .fillMaxWidth()
            .height(MaterialTheme.spacing.extraSmall)
            .clip(MaterialTheme.shapes.small)
    )
}

/**
 * Returns appropriate color based on similarity percentage.
 */
private fun getSimilarityColor(similarityPercentage: Double): Color {
    return when {
        similarityPercentage > 80 -> Color(0xFF4CAF50) // Green
        similarityPercentage > 50 -> Color(0xFFFFC107) // Amber
        else -> Color(0xFFFF5722) // Deep Orange
    }
}

/**
 * Expanded details for a source including author and similarity badge.
 */
@Composable
private fun ExpandedSourceDetails(source: SourceUi) {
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
            SimilarityBadge(source.similarityPercentage)
        }
    }
}

/**
 * Similarity percentage badge.
 */
@Composable
private fun SimilarityBadge(similarityPercentage: Double) {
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
            text = "${similarityPercentage}% Match",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Collapsed author display for a source.
 */
@Composable
private fun CollapsedSourceAuthor(authors: String) {
    Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
    Text(
        text = authors,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Checks if two timestamps are from the same day.
 */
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

/**
 * Displays a text with search highlights.
 *
 * @param text The full text content to display
 * @param searchQuery The query to highlight in the text (case insensitive)
 * @param style The text style to apply
 * @param color The text color
 * @param modifier Modifier to apply to the text
 */
@Composable
fun HighlightedText(
    text: String,
    searchQuery: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    if (searchQuery.isBlank()) {
        // If no search query, just display the regular text
        Text(
            text = text,
            style = style,
            color = color,
            modifier = modifier
        )
        return
    }

    // Get the highlight color outside the remember block
    val highlightColor = MaterialTheme.colorScheme.secondaryContainer

    val annotatedString = remember(text, searchQuery) {
        buildAnnotatedString {
            append(text)

            // Find all occurrences where text starts with the search query (case insensitive)
            val indices = mutableListOf<IntRange>()
            val textLower = text.lowercase()
            val queryLower = searchQuery.lowercase()

            // Split the text into words
            val words = textLower.split(Regex("\\s+"))
            var currentIndex = 0

            // Check each word if it starts with the search query
            for (word in words) {
                if (word.startsWith(queryLower)) {
                    val startIndex = textLower.indexOf(word, currentIndex)
                    if (startIndex >= 0) {
                        indices.add(startIndex until (startIndex + queryLower.length))
                    }
                }
                // Move current index past this word
                val wordIndex = textLower.indexOf(word, currentIndex)
                if (wordIndex >= 0) {
                    currentIndex = wordIndex + word.length
                }
            }

            // Apply background spans for all matches
            indices.forEach { range ->
                addStyle(
                    style = SpanStyle(
                        background = highlightColor,
                    ),
                    start = range.first,
                    end = range.last + 1
                )
            }
        }
    }

    Text(
        text = annotatedString,
        style = style,
        modifier = modifier
    )
}

private val JumpToBottomThreshold = 56.dp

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
            isCreditSufficient = false,
            remainingCredit = 2,
            messages = messages,
            selectedMessageIds = emptySet(),
            listState = rememberLazyListState(),
            searchQuery = "",
            searchResultIds = emptyList(),
            currentSearchResultIndex = -1,
            onToggleSelection = {},
            onAssistantMessageAnimationIsOver = {},
            onRefreshClick = { _, _ -> },
            onWatchAdsClick = { _ -> },
            onUseCreditToDisplayMessageClick = { _ -> },
            onJumpToBottomClick = {}
        )
    }
}
