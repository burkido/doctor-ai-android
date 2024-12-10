package com.burkido.auth.presentation.login

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.credentials.GetCredentialRequest
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.presentation.AccountManager
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.MedicineAIPasswordTextField
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.UiText
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.medicineai.auth.presentation.R
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

@Composable
fun LoginRoute(
    onForgotPasswordClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onSuccessfullyLoggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onAction(LoginAction.StartInputCollect)
    }

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToForgotPassword },
        onEvent = onForgotPasswordClick,
        onClear = { viewModel.onAction(LoginAction.OnConsumeForgotPasswordNavigationEvent) })

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToSignUp },
        onEvent = onSignUpClick,
        onClear = { viewModel.onAction(LoginAction.OnConsumeSignUpNavigationEvent) }
    )

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToHome },
        onEvent = onSuccessfullyLoggedIn,
        onClear = { viewModel.onAction(LoginAction.OnConsumeSuccessfulLoginNavigationEvent) }
    )

    HandleOneTimeEventContent(
        state = state,
        shouldRender = { it.userMessage != UiText.Empty },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.error),
                onDismiss = { viewModel.onAction(LoginAction.OnConsumeUserMessageEvent) },
                description = state.userMessage.asString(),
            )
        },
    )

    LoginScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

fun createNonce(): String {
    val rawNonce = UUID.randomUUID().toString()
    val bytes = rawNonce.toByteArray()
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(bytes)
    return digest.fold(initial = "") { str, it ->
        str + "%02x".format(it)
    }
}

@Composable
private fun LoginScreen(
    state: LoginState,
    onAction: (action: LoginAction) -> Unit
) {
    val componentActivity = LocalContext.current as ComponentActivity
    val scope = rememberCoroutineScope()
    val accountManager = remember { AccountManager(componentActivity) }

    LaunchedEffect(true) {
        val result = accountManager.signIn()
        //onRetrieveCredential(result)
    }


    val signInWithGoogleOption: GetSignInWithGoogleOption =
        GetSignInWithGoogleOption.Builder("775318479403-ll65vpgudhnri56scec7c6vo56774kc0.apps.googleusercontent.com")
            .setNonce(createNonce())
            .build()

    val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId("775318479403-ll65vpgudhnri56scec7c6vo56774kc0.apps.googleusercontent.com")
        .setAutoSelectEnabled(true)
        .setNonce(createNonce())
    .build()

    val request: GetCredentialRequest = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()


    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = MaterialTheme.spacing.medium,
                    vertical = MaterialTheme.spacing.xlarge
                )
                .padding(top = MaterialTheme.spacing.medium)
        ) {
            Text(
                text = stringResource(R.string.user_greeting),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.welcome_to_app),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(48.dp))
            MedicineAITextField(
                state = state.emailState,
                startIcon = BoltIcon,
                endIcon = null,
                keyboardType = KeyboardType.Email,
                hint = stringResource(R.string.example_email),
                title = stringResource(R.string.email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            MedicineAIPasswordTextField(
                state = state.passwordState,
                isPasswordVisible = state.isPasswordVisible,
                onTogglePasswordVisibility = { onAction(LoginAction.OnTogglePasswordVisibilityClick) },
                hint = stringResource(id = R.string.enter_your_password),
                title = stringResource(id = R.string.password),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            Text(
                text = stringResource(id = R.string.forgot_password),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onAction(LoginAction.OnForgotPasswordClick) }
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            MedicineAIActionButton(
                text = stringResource(id = R.string.login),
                isLoading = false,
                enabled = state.isLoginEnabled,
                onClick = { onAction(LoginAction.OnLoginClick) },
            )

            val annotatedString = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    append(stringResource(id = R.string.dont_have_an_account) + " ")
                    pushStringAnnotation(
                        tag = "clickable_text",
                        annotation = stringResource(id = R.string.sign_up)
                    )
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    ) {
                        append(stringResource(id = R.string.sign_up))
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .weight(1f),
                contentAlignment = Alignment.BottomCenter
            ) {
                ClickableText(
                    text = annotatedString,
                    onClick = { offset ->
                        annotatedString.getStringAnnotations(
                            tag = "clickable_text",
                            start = offset,
                            end = offset
                        ).firstOrNull()?.let {
                            onAction(LoginAction.OnSignUpClick)
                        }
                    }
                )
            }
        }
    }
    HandleOneTimeEventContent(
        state = state,
        shouldRender = { it.userMessage != UiText.Empty },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.error),
                onDismiss = { onAction(LoginAction.OnConsumeUserMessageEvent) },
                description = state.userMessage.asString(),
            )
        },
    )
}

@Composable
private fun ObserveAllChanges(
    state: LoginState,
    onForgotPasswordClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onSuccessfullyLoggedIn: () -> Unit,
    onClearForgotPasswordEvent: () -> Unit,
    onClearSignUpEvent: () -> Unit,
    onClearSuccessfulLoginEvent: () -> Unit
) {
    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToForgotPassword },
        onEvent = onForgotPasswordClick,
        onClear = onClearForgotPasswordEvent
    )

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToSignUp },
        onEvent = onSignUpClick,
        onClear = onClearSignUpEvent
    )

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToHome },
        onEvent = onSuccessfullyLoggedIn,
        onClear = onClearSuccessfulLoginEvent
    )
}

@PreviewLightDark
@Composable
fun LoginScreenPreview() {
    MedicineAITheme {
        LoginScreen(
            onAction = {},
            state = LoginState()
        )
    }
}
