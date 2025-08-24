package com.burkido.presentation.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.DocumentScannerIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.SendIcon
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.presentation.designsystem.R

@Composable
fun MedicineAIChatMessageInputTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    hint: String = stringResource(id = R.string.enter_message_placeholder),
    enabled: Boolean = true,
    onSendMessage: () -> Unit,
    onDocumentScannerClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val hasText = state.text.isNotEmpty()

    val animatedBorderColor by animateColorAsState(
        targetValue = if (isFocused) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 150),
        label = "border color"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            state = state,
            enabled = enabled,
            lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 10),
            textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onBackground),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onBackground),
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.medium)
                .background(if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = animatedBorderColor,
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = MaterialTheme.spacing.smedium, vertical = MaterialTheme.spacing.small)
                .onFocusChanged { isFocused = it.isFocused }
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, capitalization = KeyboardCapitalization.Sentences),
            onKeyboardAction = { onSendMessage() },
            decorator = { innerBox ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (state.text.isEmpty() && !isFocused) {
                        Text(
                            text = hint,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    innerBox()
                }
            }
        )

        AnimatedContent(
            targetState = hasText && enabled,
            transitionSpec = {
                (fadeIn(animationSpec = tween(150)) + scaleIn(
                    animationSpec = tween(150),
                    initialScale = 0.8f
                )) togetherWith (fadeOut(animationSpec = tween(150)) + scaleOut(
                    animationSpec = tween(150),
                    targetScale = 0.8f
                ))
            },
            label = "IconAnimation"
        ) { showSendIcon ->
            if (showSendIcon) {
                IconButton(
                    onClick = onSendMessage,
                    enabled = enabled,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .size(ICON_BUTTON_SIZE.dp)
                ) {
                    Icon(
                        imageVector = SendIcon,
                        contentDescription = stringResource(R.string.send_message),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else {
                IconButton(
                    onClick = onDocumentScannerClick,
                    enabled = enabled,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape
                        )
                        .size(ICON_BUTTON_SIZE.dp)
                ) {
                    Icon(
                        imageVector = DocumentScannerIcon,
                        contentDescription = stringResource(R.string.scan_document),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private const val ICON_BUTTON_SIZE = 42

@PreviewLightDark
@Composable
private fun MedicineAIChatMessageInputTextFieldEnabledPreview() {
    MedicineAITheme {
        MedicineAIChatMessageInputTextField(
            state = rememberTextFieldState(),
            onSendMessage = { /* Handle message */ },
            onDocumentScannerClick = { /* Handle document scan */ },
            hint = "Type your message...",
            modifier = Modifier.fillMaxWidth(),
            enabled = true
        )
    }
}

@PreviewLightDark
@Composable
private fun MedicineAIChatMessageInputTextFieldDisabledPreview() {
    MedicineAITheme {
        MedicineAIChatMessageInputTextField(
            state = rememberTextFieldState(),
            onSendMessage = { /* Handle message */ },
            onDocumentScannerClick = { /* Handle document scan */ },
            hint = "Type your message...",
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )
    }
}