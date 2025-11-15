package com.burkido.chat.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
    enabled: Boolean = true,
    onClickSendMessage: () -> Unit,
    onDocumentScannerClick: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    
    MedicineAIChatMessageInputTextField(
        modifier = modifier.padding(MaterialTheme.spacing.medium),
        state = userInputState,
        hint = stringResource(R.string.user_input_hint),
        enabled = enabled,
        onSendMessage = {
            onClickSendMessage()
            keyboardController?.hide()
        },
        onDocumentScannerClick = onDocumentScannerClick
    )
}

@PreviewLightDark
@Composable
private fun UserInputPreview() {
    MedicineAITheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(MaterialTheme.spacing.medium)
        ) {
            UserInput(
                modifier = Modifier,
                userInputState = TextFieldState(),
                onClickSendMessage = {},
                onDocumentScannerClick = {}
            )
        }
    }
}