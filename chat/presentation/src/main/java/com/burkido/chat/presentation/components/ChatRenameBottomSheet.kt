package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R

@Composable
fun ChatRenameBottomSheet(
    isExpanded: Boolean,
    renameInputState: String,
    onDismiss: () -> Unit,
    onRenameClick: () -> Unit
) {
    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = R.string.rename),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                
                // Create a temporary TextFieldState from the String
                val textFieldState = rememberTextFieldState(initialText = renameInputState)
                
                MedicineAITextField(
                    state = textFieldState,
                    startIcon = Icons.Outlined.Edit,
                    endIcon = null,
                    keyboardType = KeyboardType.Text,
                    hint = stringResource(R.string.new_title),
                    title = stringResource(R.string.new_title),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                MedicineAIActionButton(
                    text = stringResource(id = R.string.rename),
                    isLoading = false,
                    enabled = textFieldState.text.isNotEmpty(),
                    onClick = onRenameClick
                )
            }
        }
    }
}