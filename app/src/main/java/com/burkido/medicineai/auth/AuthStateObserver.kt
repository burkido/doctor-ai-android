package com.burkido.medicineai.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.core.datastore.DatastoreKeys
import com.burkido.core.datastore.DatastoreProvider
import timber.log.Timber

@Composable
fun AuthStateObserver(
    datastoreProvider: DatastoreProvider,
    onNavigateToLogin: () -> Unit
) {
    val currentNavigateToLogin by rememberUpdatedState(onNavigateToLogin)
    
    val authFailure by datastoreProvider
        .readBooleanValueStream(DatastoreKeys.KEY_AUTH_FAILURE, false)
        .collectAsStateWithLifecycle(initialValue = false)
    
    LaunchedEffect(authFailure) {
        if (authFailure) {
            Timber.d("Authentication failure detected, navigating to login screen")
            datastoreProvider.setValue(DatastoreKeys.KEY_AUTH_FAILURE, false)
            currentNavigateToLogin()
        }
    }
}