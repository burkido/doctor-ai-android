package com.burkido.auth.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.burkido.auth.data.logGoogleSignInFailure
import com.burkido.auth.domain.SocialAuthentication
import com.burkido.auth.domain.model.SocialLoginResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.medicineai.core.analytics.Logger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class GoogleAuthClient @Inject constructor(
    @ApplicationContext private val context: Context,
    private val credentialManager: CredentialManager,
    private val firebaseAuth: FirebaseAuth,
    private val logger: Logger
) : SocialAuthentication {

    override suspend fun connectSocialAccount(): SocialLoginResult? {
        return try {
            val result = buildCredentialRequest()
            handleSignIn(result)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            val errorMessage = "GoogleAuthClient error: ${e::class.simpleName} - ${e.message}"
            logger.logGoogleSignInFailure(errorMessage)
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
                val errorMessage = "GoogleIdTokenParsingException: ${e.message}"
                logger.logGoogleSignInFailure(errorMessage)
                null
            } catch (e: Exception) {
                val errorMessage = "Firebase sign-in error: ${e::class.simpleName} - ${e.message}"
                logger.logGoogleSignInFailure(errorMessage)
                null
            }
        } else {
            val errorMessage = "Invalid credential type: ${credential.javaClass.simpleName}, expected: ${GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL}"
            logger.logGoogleSignInFailure(errorMessage)
            return null
        }
    }

    private suspend fun buildCredentialRequest(): GetCredentialResponse {
        return try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId("864174315591-sboh0knmr9bib0jb6r7a9rn07anh44s1.apps.googleusercontent.com")
                        .setAutoSelectEnabled(true)
                        .build()
                )
                .build()

            credentialManager.getCredential(request = request, context = context)
        } catch (e: Exception) {
            val errorMessage = "CredentialManager error: ${e::class.simpleName} - ${e.message}"
            logger.logGoogleSignInFailure(errorMessage)
            throw e
        }
    }

    suspend fun signOut() {
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
            firebaseAuth.signOut()
        } catch (e: Exception) {
            throw e
        }
    }
}
