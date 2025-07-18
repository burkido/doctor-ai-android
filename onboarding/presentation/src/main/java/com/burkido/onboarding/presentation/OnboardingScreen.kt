package com.burkido.onboarding.presentation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.burkido.onboarding.presentation.components.HexagonalButton
import com.burkido.onboarding.presentation.components.OnboardingPage
import com.burkido.onboarding.presentation.model.ImageSource
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import kotlinx.coroutines.launch

@Composable
fun OnboardingRoute(
    onOnboardingCompleted: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state,
        condition = { it.isCompleted },
        onEvent = {
            when (state.screenToNavigate) {
                "LOGIN" -> onOnboardingCompleted()
                "PAYWALL" -> onOnboardingCompleted()
                else -> Unit
            }
        },
        onClear = { }
    )

    OnboardingScreen(onAction = viewModel::onAction)
}

@Composable
private fun OnboardingScreen(
    onAction: (OnboardingAction) -> Unit,
) {
    val pages = listOf(
        OnboardingPage.FirstScreen,
        OnboardingPage.SecondScreen,
        OnboardingPage.ThirdScreen,
        OnboardingPage.FourthScreen,
    )

    val pagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f
    ) { pages.size }

    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val screenHeightInDp = configuration.screenHeightDp.dp
    val screenWidthInDp = configuration.screenWidthDp.dp
    val isSmallDevice = screenHeightInDp < SMALL_DEVICE_MAXIMUM_HEIGHT_IN_DP
    val isTablet = screenWidthInDp > TABLET_MINIMUM_WIDTH_IN_DP

    val buttonSize = when {
        isTablet -> 100.dp
        isSmallDevice -> 60.dp
        else -> 80.dp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF054140))
            .safeDrawingPadding()
    ) {
        // For tablets, create a contained experience
        // For phones, use the full screen area
        Box(
            modifier = if (isTablet) {
                Modifier
                    .widthIn(max = 600.dp)
                    .heightIn(max = 900.dp)
                    .align(Alignment.Center)
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            // Background half-circle
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                val halfCircleRadius = if (isTablet) {
                    size.width / 2f
                } else {
                    size.width / 1.5f
                }

                drawCircle(
                    color = Color(0xFF226A4C),
                    radius = halfCircleRadius,
                    center = Offset(
                        size.width / 2,
                        if (isTablet) size.height / 1.2f else size.height / 1.8f
                    )
                )
            }

            // Page indicator at top
            HorizontalPagerIndicator(
                pagerState = pagerState,
                indicatorModifier = Modifier
                    .padding(top = MaterialTheme.spacing.medium)
                    .padding(MaterialTheme.spacing.extraSmall)
                    .height(MaterialTheme.spacing.small)
                    .clip(CircleShape),
                animateIndicator = true,
            )

            // Page content
            HorizontalPager(
                state = pagerState,
                verticalAlignment = Alignment.Top,
            ) { position ->
                PagerScreen(
                    onBoardingPage = pages[position],
                    isTablet = isTablet,
                    isSmallDevice = isSmallDevice
                )
            }

            // Navigation button at bottom
            HexagonalButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = MaterialTheme.spacing.xlarge),
                iconSize = buttonSize,
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onAction(OnboardingAction.OnOnboardingCompleted)
                    }
                }
            )
        }
    }
}

@Composable
private fun PagerScreen(
    onBoardingPage: OnboardingPage,
    isTablet: Boolean = false,
    isSmallDevice: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacing.xxlarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Image handling with proper sizing
        OnboardingImageHandler(
            imageSource = onBoardingPage.image,
            isSmallDevice = isSmallDevice,
            isTablet = isTablet
        )

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (isSmallDevice) Modifier
                    else Modifier.padding(bottom = if (isTablet) 150.dp else 128.dp)
                ),
            verticalArrangement = if (isSmallDevice) Arrangement.Top else Arrangement.Center
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium),
                text = stringResource(id = onBoardingPage.title),
                style = if (isTablet) MaterialTheme.typography.headlineMedium
                else MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = Color(0xFFFFFFFF)
            )

            if (isSmallDevice.not()) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacing.large),
                    text = stringResource(id = onBoardingPage.description),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFFFFFFF)
                )
            }
        }
    }
}

@Composable
private fun HorizontalPagerIndicator(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    indicatorModifier: Modifier = Modifier,
    animateIndicator: Boolean,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(pagerState.pageCount) { index ->
            Indicator(
                isSelected = index == pagerState.currentPage,
                selectedColor = Color(0xFF3CA46D),
                unSelectedColor = Color(0xFF226A4C),
                modifier = indicatorModifier,
                animate = animateIndicator
            )
        }
    }
}

@Composable
private fun Indicator(
    modifier: Modifier,
    isSelected: Boolean,
    selectedColor: Color,
    unSelectedColor: Color,
    animate: Boolean = true,
) {
    val width = animateDpAsState(
        targetValue = if (isSelected && animate) 50.dp else 20.dp,
        label = "indicatorWidth",
    )

    Box(
        modifier = modifier
            .width(width.value)
            .background(if (isSelected) selectedColor else unSelectedColor)
    )
}

@Composable
private fun OnboardingImageHandler(
    imageSource: ImageSource,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    isSmallDevice: Boolean,
    isTablet: Boolean = false
) {
    // Calculate appropriate image size constraints
    val imageModifier = if (isTablet) {
        // For tablets - make images larger while maintaining aspect ratio
        modifier
            .fillMaxWidth(0.95f) // Increased from 0.8f to 0.95f for larger tablets
            .wrapContentHeight()
            .padding(horizontal = MaterialTheme.spacing.medium)
    } else {
        // For phones - full width as in original design
        modifier.fillMaxWidth()
    }

    when (imageSource) {
        is ImageSource.Drawable -> {
            Image(
                modifier = imageModifier,
                painter = painterResource(id = imageSource.resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop
            )
        }

        is ImageSource.Raw -> {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(imageSource.resId))

            // Height constraints based on device type
            val lottieModifier = if (isTablet) {
                // Increased height for tablets
                imageModifier.heightIn(min = 320.dp, max = 420.dp)
            } else if (isSmallDevice) {
                imageModifier
            } else {
                imageModifier.heightIn(min = LOTTIE_ANIMATION_HEIGHT_IN_DP)
            }

            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = lottieModifier
            )
        }
    }
}

// Constants
private val LOTTIE_ANIMATION_HEIGHT_IN_DP = 360.dp
private val SMALL_DEVICE_MAXIMUM_HEIGHT_IN_DP = 650.dp
private val TABLET_MINIMUM_WIDTH_IN_DP = 600.dp

@Preview
@Composable
private fun OnboardingScreenPreview() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}

@Preview(device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun OnboardingScreenPreviewMediumTablet() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}

@Preview(name = "Small Device", device = "spec:width=480px,height=800px,dpi=240")
@Composable
private fun OnboardingScreenPreviewSmallDevice() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}

@Preview(name = "Mid Device", device = "id:pixel_xl")
@Composable
private fun OnboardingScreenPreviewMidDevice() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}