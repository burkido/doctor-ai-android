package com.burkido.auth.presentation

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import kotlin.coroutines.cancellation.CancellationException

data class SocialLoginResult(
    val id: String? = null,
    val username: String? = null,
)

class GoogleAuthClient(private val context: Context) {

    private val credentialManager = CredentialManager.create(context)
    private val firebaseAuth = FirebaseAuth.getInstance()

    fun isSignedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    suspend fun signIn(): SocialLoginResult? {
        return try {
            val result = buildCredentialRequest()
            handleSignIn(result)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Timber.e(e, "signIn error: ${e.message}")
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
                Timber.d("signInWithCredential: ${authResult.user}")
                SocialLoginResult(
                    id = authResult.user?.uid,
                    username = authResult.user?.displayName
                )
            } catch (e: GoogleIdTokenParsingException) {
                Timber.e(e, "GoogleIdTokenParsingException: ${e.message}")
                null
            }
        }
        Timber.e("credential is not GoogleIdTokenCredential")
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