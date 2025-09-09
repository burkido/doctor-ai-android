package com.burkido.presentation.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.presentation.designsystem.R
import kotlinx.coroutines.delay

@Composable
fun MedicineAIActionButton(
    modifier: Modifier = Modifier,
    text: String,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            disabledContentColor = MaterialTheme.colorScheme.onTertiary
        ),
        shape = shape,
        modifier = modifier
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MaterialTheme.spacing.small),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(20.dp)
                    .alpha(if (isLoading) 1f else 0f),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = text,
                modifier = Modifier.alpha(if (isLoading) 0f else 1f),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun MedicineAIOutlinedActionButton(
    modifier: Modifier = Modifier,
    text: String,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onBackground,
        ),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.onBackground
        ),
        shape = RoundedCornerShape(100f),
        modifier = modifier
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MaterialTheme.spacing.small),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(15.dp)
                    .alpha(if (isLoading) 1f else 0f),
                strokeWidth = 1.5.dp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = text,
                modifier = Modifier.alpha(if (isLoading) 0f else 1f),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
fun MedicineAITimerActionButton(
    initialTimerValue: Int,
    textWhenEnabledRes: Int,
    textWhenDisabledRes: Int,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    var timerValue by remember { mutableIntStateOf(initialTimerValue) }
    var isTimerRunning by remember { mutableStateOf(initialTimerValue > 0) }

    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            while (timerValue > 0) {
                delay(1_000L)
                timerValue--
            }
            isTimerRunning = false
        }
    }

    val buttonText = if (isTimerRunning) {
        "${stringResource(id = textWhenEnabledRes)} $timerValue"
    } else {
        stringResource(id = textWhenDisabledRes)
    }

    MedicineAIActionButton(
        text = buttonText,
        isLoading = isLoading,
        enabled = !isTimerRunning && !isLoading,
        onClick = onClick,
        modifier = modifier
    )
}

@PreviewLightDark
@Composable
private fun MedicineAIActionButtonPreview() {
    MedicineAITheme {
        MedicineAIActionButton(
            text = "Sign In",
            isLoading = false,
            onClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun MedicineAIOutlinedActionButtonPreview() {
    MedicineAITheme {
        MedicineAIOutlinedActionButton(
            text = "Sign In",
            isLoading = false,
            onClick = {}
        )
    }
}

@PreviewLightDark
@Composable
fun TimerActionButtonPreview() {
    MedicineAITheme {
        MedicineAITimerActionButton(
            initialTimerValue = 10, // Set to a short timer for preview
            textWhenEnabledRes = R.string.timer_button_enabled_send,
            textWhenDisabledRes = R.string.resend,
            onClick = { }
        )
    }
}

