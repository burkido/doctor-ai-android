package com.burkido.auth.data

import com.burkido.auth.di.GoogleAuthentication
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.SocialAuthentication
import com.burkido.auth.domain.model.SocialLoginResult
import com.burkido.auth.domain.model.User
import com.burkido.core.domain.AuthInfo
import com.burkido.core.domain.SessionStorage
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
    private val sessionStorage: SessionStorage
) : AuthRepository {

    override suspend fun fetchMe(): Result<Boolean, DataError.Network> {
        return httpClient
            .get<User>("users/me")
            .map { it.isPremium }
    }

    override suspend fun login(
        email: String,
        password: String
    ): EmptyDataResult<DataError.Network> {
        // Prepare form parameters
        val formParameters = mapOf(
            "username" to email, // Match "username" field expected by OAuth2PasswordRequestForm
            "password" to password,
            "grant_type" to "", // Optional field
            "scope" to "", // Optional field
            "client_id" to "", // Optional field
            "client_secret" to "" // Optional field
        )

        // Make the form-encoded request
        val result = httpClient.postFormUrlEncoded<LoginResponse>(
            route = "auth/login",
            formParameters = formParameters
        )

        Timber.d("login result: $result")

        if (result is Result.Success) {
            sessionStorage.setAuthInfo(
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

    override suspend fun loginOverGoogle(email: String): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<LoginOverGoogleRequest, LoginResponse>(
            route = "auth/login-google",
            body = LoginOverGoogleRequest(email = email)
        )
        if (result is Result.Success) {
            sessionStorage.setAuthInfo(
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
            googleAuthClient.connectSocialAccount()?.let { socialLoginResult ->
                Result.Success(socialLoginResult)
            } ?: Result.Failure(DataError.Network.UNKNOWN)
        } catch (e: Exception) {
            Result.Failure(DataError.Network.UNKNOWN)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        inviteCode: String?,
        inviterId: String?
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<RegisterRequest, Unit>(
            route = "auth/register",
            body = RegisterRequest(
                email = email,
                password = password,
                inviteCode = inviteCode,
                inviterId = inviterId
            )
        )
        return result.asEmptyDataResult()
    }

    override suspend fun registerOverGoogle(
        googleId: String,
        email: String,
        fullName: String,
        inviteCode: String?,
        inviterId: String?
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<RegisterOverGoogleRequest, Unit>(
            route = "auth/register-google",
            body = RegisterOverGoogleRequest(
                googleId = googleId,
                email = email,
                fullName = fullName,
                inviteCode = inviteCode,
                inviterId = inviterId
            )
        )
        return result.asEmptyDataResult()
    }

    override suspend fun forgotPassword(email: String): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<ForgotPasswordRequest, Unit>(
            route = "auth/forgot-password",
            body = ForgotPasswordRequest(
                email = email
            )
        )
        return result.asEmptyDataResult()
    }

    override suspend fun resetPassword(
        token: String,
        newPassword: String
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<ResetPasswordRequest, Unit>(
            route = "auth/reset-password",
            body = ResetPasswordRequest(
                token = token,
                newPassword = newPassword
            )
        )
        return result.asEmptyDataResult()
    }
}