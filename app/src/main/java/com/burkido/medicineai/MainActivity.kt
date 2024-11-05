package com.burkido.medicineai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.medicineai.ui.MedicineAIApp
import com.burkido.medicineai.ui.rememberMedicineAIAppState
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen().apply {
            setKeepOnScreenCondition { viewModel.uiState.value.isCheckingAuth }
        }
        enableEdgeToEdge()
        setContent {
            MedicineAITheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!uiState.isCheckingAuth) {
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