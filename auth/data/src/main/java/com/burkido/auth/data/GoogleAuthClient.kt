package com.burkido.auth.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.burkido.auth.domain.SocialAuthentication
import com.burkido.auth.domain.model.SocialLoginResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class GoogleAuthClient @Inject constructor(
    @ApplicationContext private val context: Context,
    private val credentialManager: CredentialManager,
    private val firebaseAuth: FirebaseAuth
) : SocialAuthentication {

    override suspend fun connectSocialAccount(): SocialLoginResult? {
        return try {
            Timber.d("[Social Login - Google] Starting sign-in process")
            val result = buildCredentialRequest()
            Timber.d("[Social Login - Google] Credential request completed successfully: Result: $result")
            handleSignIn(result)
        } catch (e: Exception) {
            Timber.e("[Social Login - Google] Error during sign-in: ${e.message}")
            if (e is CancellationException) throw e
            null
        }
    }

    private suspend fun handleSignIn(result: GetCredentialResponse): SocialLoginResult? {
        val credential = result.credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            return try {
                val tokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(tokenCredential.idToken, null)
                val authResult = firebaseAuth.signInWithCredential(authCredential).await()
                SocialLoginResult(
                    id = authResult.user?.uid.orEmpty(),
                    email = authResult.user?.email.orEmpty(),
                    username = authResult.user?.displayName.orEmpty()
                )
            } catch (e: GoogleIdTokenParsingException) {
                null
            }
        }
        return null
    }

    private suspend fun buildCredentialRequest(): GetCredentialResponse {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(
                GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("864174315591-sboh0knmr9bib0jb6r7a9rn07anh44s1.apps.googleusercontent.com")
                    .setAutoSelectEnabled(false)
                    .build()
            )
            .build()

        return credentialManager.getCredential(request = request, context = context)
    }

    suspend fun signOut() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        firebaseAuth.signOut()
    }
}