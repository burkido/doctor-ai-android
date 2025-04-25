package com.medicineai.help.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.MedicineAIToolbar
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.medicineai.core.analytics.TrackScreenViewEvent

private const val MAX_FEEDBACK_LENGTH = 500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    onBackClick: () -> Unit,
    viewModel: HelpViewModel = hiltViewModel()
) {
    TrackScreenViewEvent(screenName = "Help")

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.onAction(HelpAction.StartInputCollect)
    }
    
    Scaffold(
        topBar = {
            MedicineAIToolbar(
                showBackButton = true,
                title = stringResource(id = R.string.help_screen_title),
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        HelpScreenContent(
            modifier = Modifier.padding(paddingValues),
            state = state,
            onSendClick = { viewModel.onAction(HelpAction.OnSendFeedback) }
        )

        HandleOneTimeEventContent(
            state = state,
            shouldRender = { it.showSuccessDialog },
            content = {
                MedicineAIDialog(
                    title = stringResource(id = R.string.feedback_success_title),
                    description = stringResource(id = R.string.feedback_success_message),
                    onDismiss = { viewModel.onAction(HelpAction.SuccessDialogConsumed) },
                    primaryButton = {
                        MedicineAIActionButton(
                            text = stringResource(id = R.string.feedback_success_button),
                            isLoading = false,
                            onClick = { viewModel.onAction(HelpAction.SuccessDialogConsumed) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                )
            }
        )
    }
}

@Composable
private fun HelpScreenContent(
    modifier: Modifier = Modifier,
    state: HelpState,
    onSendClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = MaterialTheme.spacing.medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

            FeedbackTextField(
                state = state.feedbackState,
                hint = stringResource(id = R.string.help_feedback_hint),
                maxLength = MAX_FEEDBACK_LENGTH,
                error = state.errorMessage?.asString(),
                hitFeedbackContentLimit = state.hitFeedbackContentLimit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

            MedicineAIActionButton(
                text = stringResource(id = R.string.help_send_button),
                isLoading = state.isLoading,
                enabled = state.feedbackState.text.isNotEmpty(),
                onClick = onSendClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FeedbackTextField(
    state: TextFieldState,
    hint: String,
    maxLength: Int,
    modifier: Modifier = Modifier,
    error: String? = null,
    hitFeedbackContentLimit: Boolean = false,
) {
    Column(modifier = modifier) {
        BasicTextField(
            state = state,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(MaterialTheme.shapes.small)
                .border(
                    width = 1.dp,
                    color = when {
                        error != null -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outline
                    },
                    shape = MaterialTheme.shapes.small
                )
                .padding(MaterialTheme.spacing.medium),
            decorator = { innerTextField ->
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        if (state.text.isEmpty()) {
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                        innerTextField()
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MaterialTheme.spacing.small)
                    ) {
                        if (error != null) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                        }
                        Text(
                            text = "${state.text.length}/$maxLength",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hitFeedbackContentLimit) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                }
            }
        )
    }
}

@PreviewLightDark
@Composable
private fun HelpScreenPreview() {
    MedicineAITheme {
        HelpScreenContent(
            state = HelpState(),
            onSendClick = {}
        )
    }
}