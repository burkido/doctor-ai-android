package com.burkido.auth.data

import com.burkido.auth.di.GoogleAuthentication
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.SocialAuthentication
import com.burkido.auth.domain.SocialLoginResult
import com.burkido.core.domain.AuthInfo
import com.burkido.core.domain.SessionStorage
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.network.post
import io.ktor.client.HttpClient
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient,
    @GoogleAuthentication private val googleAuthClient: SocialAuthentication,
    private val sessionStorage: SessionStorage
) : AuthRepository {

    override suspend fun login(
        email: String,
        password: String
    ): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<LoginRequest, LoginResponse>(
            route = "auth/login",
            body = LoginRequest(
                email = email,
                password = password
            )
        )
        if (result is Result.Success) {
            sessionStorage.setAuthInfo(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId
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
                    userId = result.data.userId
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