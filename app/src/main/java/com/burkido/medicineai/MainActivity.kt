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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen().apply {
            setKeepOnScreenCondition { viewModel.uiState.value.isCheckingAuth }
        }
        val surfaceContainerLight = Color(0xFFC8EADC)
        val surfaceContainerDark = Color(0xFF1B2122)

        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val systemBarStyle = when (currentNightMode) {
            Configuration.UI_MODE_NIGHT_NO -> SystemBarStyle.light(surfaceContainerLight.toArgb(), surfaceContainerDark.toArgb())
            Configuration.UI_MODE_NIGHT_YES -> SystemBarStyle.dark(surfaceContainerDark.toArgb())
            else -> SystemBarStyle.auto(lightScrim = surfaceContainerLight.toArgb(), darkScrim = surfaceContainerDark.toArgb())
        }

        when (currentNightMode) {
            Configuration.UI_MODE_NIGHT_NO -> { Timber.d("TESTALO Light mode") }
            Configuration.UI_MODE_NIGHT_YES -> { Timber.d("TESTALO Dark mode") }
            else -> { Timber.d("TESTALO Auto mode") }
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

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    if (uiState.startDestination.isNotEmpty()) {
                        val appState = rememberMedicineAIAppState()
                        MedicineAIApp(
                            appState = appState,
                            startDestination = uiState.startDestination
                        )
                    }
                }
            }
        }
    }
}