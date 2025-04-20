package com.burkido.auth.data

import com.burkido.auth.di.GoogleAuthentication
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.SocialAuthentication
import com.burkido.auth.domain.model.SocialLoginResult
import com.burkido.core.datastore.AuthInfo
import com.burkido.core.datastore.SecureDatastoreProvider
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.domain.result.map
import com.burkido.core.network.get
import com.burkido.core.network.post
import com.burkido.core.network.postFormUrlEncoded
import io.ktor.client.HttpClient
import timber.log.Timber
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient,
    @GoogleAuthentication private val googleAuthClient: SocialAuthentication,
    private val secureDataStoreProvider: SecureDatastoreProvider
) : AuthRepository {

    override suspend fun fetchMe(): Result<Boolean, DataError.Network> {
        return httpClient
            .get<UserNetwork>("users/me")
            .map { it.isPremium }
    }

    override suspend fun login(
        email: String,
        password: String
    ): EmptyDataResult<DataError.Network> {
        // Prepare form parameters
        val formParameters = mapOf(
            "grant_type" to "password",
            "username" to email, // Match "username" field expected by OAuth2PasswordRequestForm
            "password" to password,
            "scope" to "", // Optional field
            "client_id" to "", // Optional field
            "client_secret" to "" // Optional field
        )

        // Make the form-encoded request
        val result = httpClient.postFormUrlEncoded<LoginResponse>(
            route = "auth/login",
            formParameters = formParameters
        )

        if (result is Result.Success) {
            secureDataStoreProvider.setValue(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    remainingCredits = result.data.remainingCredits
                )
            )
        }

        return result.asEmptyDataResult()
    }

    override suspend fun loginOverGoogle(googleId: String, email: String, username: String): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<LoginOverGoogleRequest, LoginResponse>(
            route = "auth/login-google",
            body = LoginOverGoogleRequest(googleId = googleId, email = email, username = username)
        )
        if (result is Result.Success) {
            secureDataStoreProvider.setValue(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    remainingCredits = result.data.remainingCredits
                )
            )
        }
        return result.asEmptyDataResult()
    }

    override suspend fun googleSignIn(): Result<SocialLoginResult, DataError.Network> {
        return try {
            Timber.d("[Social Login - Google] Attempting to connect Google account")
            googleAuthClient.connectSocialAccount()?.let { socialLoginResult ->
                Result.Success(socialLoginResult)
            } ?: run {
                Timber.d("[Social Login - Google] Google sign-in failed")
                Result.Failure(DataError.Network.Unknown)
            }
            //Result.Failure(DataError.Network.Unknown)
        } catch (e: Exception) {
            Timber.e("[Social Login - Google] Error during Google sign-in: ${e.message}")
            Result.Failure(DataError.Network.Unknown)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        inviteCode: String?,
        inviterId: String?
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<RegisterRequest, RegisterResponse>(
            route = "auth/register",
            body = RegisterRequest(
                email = email,
                password = password,
                inviteCode = inviteCode,
                inviterId = inviterId
            )
        )
        if (result is Result.Success) {
            secureDataStoreProvider.setValue(
                AuthInfo(
                    accessToken = "",
                    refreshToken = "",
                    userId = result.data.id,
                    isPremium = false,
                    remainingCredits = 0
                )
            )
        }
        return result.asEmptyDataResult()
    }

    override suspend fun registerOverGoogle(
        googleId: String,
        email: String,
        fullName: String,
        inviteCode: String?,
        inviterId: String?
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<RegisterOverGoogleRequest, GoogleRegisterResponse>(
            route = "auth/register-google",
            body = RegisterOverGoogleRequest(
                googleId = googleId,
                email = email,
                fullName = fullName,
                inviteCode = inviteCode,
                inviterId = inviterId
            )
        )
        if (result is Result.Success) {
            secureDataStoreProvider.setValue(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    remainingCredits = result.data.remainingCredits
                )
            )
        }
        return result.asEmptyDataResult()
    }

    override suspend fun forgotPassword(email: String): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<ForgotPasswordRequest, Unit>(
            route = "auth/password-recovery",
            body = ForgotPasswordRequest(email = email)
        )
        return result.asEmptyDataResult()
    }

    override suspend fun resetPassword(
        token: String,
        newPassword: String
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<ResetPasswordRequest, Unit>(
            route = "auth/reset-password/",
            body = ResetPasswordRequest(
                token = token,
                newPassword = newPassword
            )
        )
        return result.asEmptyDataResult()
    }

    override suspend fun verifyAccount(code: String): EmptyDataResult<DataError.Network> {
        val userId = secureDataStoreProvider.readValue().userId

        val result = httpClient.post<VerifyAccountRequest, Unit>(
            route = "auth/verify-email",
            body = VerifyAccountRequest(
                userId = userId,
                code = code
            )
        )
        return result.asEmptyDataResult()
    }

    override suspend fun resendVerificationCode(): EmptyDataResult<DataError.Network> {
        val userId = secureDataStoreProvider.readValue().userId

        val result = httpClient.post<ResendVerificationCodeRequest, Unit>(
            route = "auth/verify-email-resend",
            body = ResendVerificationCodeRequest(userId = userId)
        )
        return result.asEmptyDataResult()
    }
}