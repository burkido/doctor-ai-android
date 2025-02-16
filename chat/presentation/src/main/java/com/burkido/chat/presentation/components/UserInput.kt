package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.burkido.presentation.designsystem.components.MedicineAIChatMessageInputTextField
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R

@Composable
fun UserInput(
    modifier: Modifier = Modifier,
    userInputState: TextFieldState,
    onClickSendMessage: () -> Unit
) {
    MedicineAIChatMessageInputTextField(
        modifier = modifier.padding(MaterialTheme.spacing.medium),
        state = userInputState,
        endIcon = Icons.AutoMirrored.Filled.Send,
        hint = stringResource(R.string.thinking),
        onSendMessage = onClickSendMessage
    )
}