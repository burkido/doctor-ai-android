package com.burkido.medicineai

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.medicineai.ui.MedicineAIApp
import com.burkido.medicineai.ui.rememberMedicineAIAppState
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.google.android.gms.ads.MobileAds
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.core.analytics.Logger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val deepLinkUri = mutableStateOf<Uri?>(null)

    @Inject
    lateinit var analyticsLogger: Logger

    @Inject
    lateinit var datastoreProvider: DatastoreProvider

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("[Reinitializing Bug] onCreate called in MainActivity")
        installSplashScreen().apply {
            setKeepOnScreenCondition { viewModel.uiState.value.isCheckingAuth }
        }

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

        enableEdgeToEdge(navigationBarStyle = systemBarStyle)

        val backgroundScope = CoroutineScope(Dispatchers.IO)

        backgroundScope.launch {
            // Initialize the Google Mobile Ads SDK on a background thread.
            MobileAds.initialize(this@MainActivity) {}
        }

        setContent {
            MedicineAITheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val appState = rememberMedicineAIAppState()

                CompositionLocalProvider(LocalAnalyticsHelper provides analyticsLogger) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        if (uiState.startDestination.isNotEmpty()) {
                            MedicineAIApp(
                                appState = appState,
                                startDestination = uiState.startDestination,
                                deepLinkUri = deepLinkUri.value,
                                datastoreProvider = datastoreProvider
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        processIntent(intent)
    }

    private fun processIntent(intent: Intent) {
        val uri = intent.data
        if (uri != null && intent.action == Intent.ACTION_VIEW) {
            deepLinkUri.value = uri
        }
    }

    override fun onPause() {
        super.onPause()
        Timber.d("[Reinitializing Bug] onPause called in MainActivity")
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("[Reinitializing Bug] onDestroy called in MainActivity")
    }

    override fun onResume() {
        super.onResume()
        Timber.d("[Reinitializing Bug] onResume called in MainActivity")
    }

    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
        Timber.d("[Reinitializing Bug] onCreate called in MainActivity")
    }
}