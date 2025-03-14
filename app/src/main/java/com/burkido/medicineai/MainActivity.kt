package com.burkido.medicineai

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.medicineai.ui.MedicineAIApp
import com.burkido.medicineai.ui.rememberMedicineAIAppState
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen().apply {
            setKeepOnScreenCondition { viewModel.uiState.value.isCheckingAuth }
        }

        val data: Uri? = intent?.data

        // Instead, the path segment is what you need
        val pathId = data?.lastPathSegment
        Timber.d("AppLink: data: $data")
        Timber.d("AppLink: pathId: $pathId")

        Timber.d("AppLink: data: $data")
        Timber.d("AppLink: id: $pathId")

        val surfaceContainerLight = Color(0xFFC8EADC)
        val surfaceContainerDark = Color(0xFF1B2122)

        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val systemBarStyle = when (currentNightMode) {
            Configuration.UI_MODE_NIGHT_NO -> SystemBarStyle.light(
                surfaceContainerLight.toArgb(),
                surfaceContainerDark.toArgb()
            )

            Configuration.UI_MODE_NIGHT_YES -> SystemBarStyle.dark(surfaceContainerDark.toArgb())
            else -> SystemBarStyle.auto(
                lightScrim = surfaceContainerLight.toArgb(),
                darkScrim = surfaceContainerDark.toArgb()
            )
        }

        enableEdgeToEdge(
            navigationBarStyle = systemBarStyle,
        )

        val backgroundScope = CoroutineScope(Dispatchers.IO)

        backgroundScope.launch {
            // Initialize the Google Mobile Ads SDK on a background thread.
            MobileAds.initialize(this@MainActivity) {}
        }

        setContent {
            MedicineAITheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val appState = rememberMedicineAIAppState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    NavHost(
                        navController = appState.navController,
                        startDestination = HomeScreen,
                        modifier = Modifier
                    ) {
                        composable<HomeScreen> {
                            HomeScreen()
                        }
                        composable<DeepLinkScreen>(
                            deepLinks = listOf(
                                navDeepLink<DeepLinkScreen>(
                                    basePath = "https://assistlyai.space"
                                )


                            )
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "The ID is $id")
                                Text(text = "The ID pathId is $pathId")
                            }
                        }
                    }

//                    if (uiState.startDestination.isNotEmpty()) {
//                        MedicineAIApp(
//                            appState = appState,
//                            startDestination = uiState.startDestination
//                        )
//                    }
                }
            }
        }
    }
}

@Serializable
data object HomeScreen

@Serializable
data class DeepLinkScreen(val id: Int)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Home screen")
    }
}

