package com.burkido.auth.presentation.register

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.auth.presentation.register.components.PasswordRequirement
import com.burkido.presentation.designsystem.BoltIcon
import com.burkido.presentation.designsystem.MedicineAITheme
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIPasswordTextField
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.components.solarFlareShaderBackground
import com.burkido.presentation.designsystem.spacing
import com.medicineai.auth.presentation.R

@Composable
fun RegisterScreenRoute() {
}

@Composable
private fun RegisterScreen() {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .solarFlareShaderBackground(
                    baseColor = MaterialTheme.colorScheme.primary,
                    backgroundColor = MaterialTheme.colorScheme.background
                )
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = MaterialTheme.spacing.medium,
                    vertical = MaterialTheme.spacing.xlarge
                )
                .padding(top = MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(id = R.string.new_account),
                style = MaterialTheme.typography.headlineMedium
            )
            val annotatedString = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    append(stringResource(id = R.string.already_have_an_account) + " ")
                    pushStringAnnotation(
                        tag = "clickable_text",
                        annotation = stringResource(id = R.string.login)
                    )
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                        )
                    ) {
                        append(stringResource(id = R.string.login))
                    }
                }
            }
            ClickableText(
                text = annotatedString,
                onClick = { offset ->
                    annotatedString.getStringAnnotations(
                        tag = "clickable_text",
                        start = offset,
                        end = offset
                    ).firstOrNull()?.let {
                    }
                }
            )
            Spacer(modifier = Modifier.height(48.dp))
            MedicineAITextField(
                state = TextFieldState(),
                startIcon = BoltIcon,
                endIcon = if (true) BoltIcon else null,
                hint = stringResource(id = R.string.example_email),
                title = stringResource(id = R.string.email),
                modifier = Modifier.fillMaxWidth(),
                additionalInfo = stringResource(id = R.string.must_be_a_valid_email),
                keyboardType = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            MedicineAIPasswordTextField(
                state = TextFieldState(),
                isPasswordVisible = false,
                onTogglePasswordVisibility = {
                    //onAction(RegisterAction.OnTogglePasswordVisibilityClick)
                },
                hint = stringResource(id = R.string.password),
                title = stringResource(id = R.string.password),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            PasswordRequirement(
                text = "Test",
                isValid = true
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.at_least_one_number),
                isValid = true
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.contains_lowercase_char),
                isValid = true
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.contains_uppercase_char),
                isValid = true
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            MedicineAIActionButton(
                text = stringResource(id = R.string.register),
                isLoading = false,
                enabled = true,
                modifier = Modifier.fillMaxWidth(),
                onClick = { }
            )
        }
    }
}

@Preview
@Composable
fun RegisterScreenPreview() {
    MedicineAITheme {
        RegisterScreen()
    }
}