package com.burkido.onboarding.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.onboarding.presentation.R
import kotlinx.coroutines.delay

// This composable can not be used in currently. Animations, texts and images must fixed
@Composable
fun OnboardingFirstPage(modifier: Modifier = Modifier) {
    var showUserMessage by remember { mutableStateOf(false) }
    var showAiMessage by remember { mutableStateOf(false) }
    var aiMessageText by remember { mutableStateOf("") }
    val aiFullMessage = stringResource(R.string.onboarding_desc_first)

    LaunchedEffect(Unit) {
        showUserMessage = true
        delay(1500)
        showAiMessage = true
        aiFullMessage.forEach {
            aiMessageText += it
            delay(25)
        }
    }

    Box(
        modifier = modifier
            .heightIn(min = 300.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Notch(
                modifier = Modifier
                    .padding(
                        top = MaterialTheme.spacing.small,
                        bottom = MaterialTheme.spacing.medium
                    )
            )

            AnimatedVisibility(
                visible = showUserMessage,
                enter = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(500))
            ) {
                MessageBubble(
                    text = stringResource(R.string.onboarding_desc_first),
                    isUser = true,
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))

            AnimatedVisibility(
                visible = showAiMessage,
                enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(500))
            ) {
                MessageBubble(
                    text = aiMessageText,
                    isUser = false
                )
            }
        }
    }
}

@Composable
fun MessageBubble(
    text: String,
    isUser: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.medium),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            ProfileImage(
                icon = painterResource(id = R.drawable.onboarding_first_img),
                size = 40.dp,
                modifier = Modifier.padding(end = MaterialTheme.spacing.small)
            )
        }

        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                .padding(MaterialTheme.spacing.medium)
                .weight(1f)
        ) {
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (isUser) {
            ProfileImage(
                icon = rememberVectorPainter(image = Icons.Default.Person),
                size = 30.dp,
                modifier = Modifier.padding(start = MaterialTheme.spacing.small)
            )
        }
    }
}

@Composable
fun ProfileImage(
    icon: Painter,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondary)
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondary),
            modifier = Modifier
                .size(size)
                .align(Alignment.Center)
        )
    }
}

@Composable
fun Notch(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 80.dp, height = 10.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
    )
}

@Preview
@Composable
private fun OnboardingFirstPagePreview() {
    MedicineAITheme {
        OnboardingFirstPage()
    }
}