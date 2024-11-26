package com.burkido.auth.presentation.setpassword

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIPasswordTextField
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.ObserveStateChange
import com.medicineai.auth.presentation.R

@Composable
fun SetPasswordRoute(
    onSetPasswordSuccessfully: () -> Unit,
    viewModel: SetPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveStateChange(
        state = state,
        condition = { state.navigateToLogin },
        onEvent = onSetPasswordSuccessfully,
        onClear = { viewModel.onAction(SetPasswordAction.OnConsumeLoginNavigationEvent) }
    )

    SetPasswordScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun SetPasswordScreen(
    state: SetPasswordState,
    onAction: (SetPasswordAction) -> Unit
) {
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = MaterialTheme.spacing.medium,
                    vertical = MaterialTheme.spacing.xlarge
                )
                .padding(top = MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(id = R.string.enter_your_password),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(48.dp))
            MedicineAIPasswordTextField(
                state = TextFieldState(),
                isPasswordVisible = state.isPasswordVisible,
                onTogglePasswordVisibility = { onAction(SetPasswordAction.OnTogglePasswordVisibilityClick) },
                hint = stringResource(id = R.string.password),
                title = stringResource(id = R.string.password),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            MedicineAIActionButton(
                text = stringResource(id = R.string.confirm),
                isLoading = state.isSettingPassword,
                enabled = true,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onAction(SetPasswordAction.OnSetPasswordClick) }
            )
        }
    }
}

@PreviewLightDark
@Composable
fun SetPasswordPreview() {
    MedicineAITheme {
        SetPasswordScreen(
            state = SetPasswordState(),
            onAction = {}
        )
    }
}