package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.presentation.designsystem.components.MedicineAIChatMessageInputTextField
import com.burkido.presentation.designsystem.theme.MedicineAITheme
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
        endIcon = SendIcon,
        hint = stringResource(R.string.user_input_hint),
        onSendMessage = onClickSendMessage
    )
}

@PreviewLightDark
@Composable
private fun UserInputPreview() {
    MedicineAITheme {
        UserInput(
            modifier = Modifier,
            userInputState = TextFieldState(),
            onClickSendMessage = {}
        )
    }
}