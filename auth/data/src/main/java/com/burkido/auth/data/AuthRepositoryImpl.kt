package com.burkido.auth.data

import com.adapty.Adapty
import com.burkido.auth.di.GoogleAuthentication
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.SocialAuthentication
import com.burkido.auth.domain.model.SocialLoginResult
import com.burkido.auth.domain.model.UserStatus
import com.burkido.core.datastore.AuthInfo
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.domain.result.map
import com.burkido.core.network.get
import com.burkido.core.network.post
import com.burkido.core.network.postFormUrlEncoded
import com.medicineai.core.analytics.Logger
import io.ktor.client.HttpClient
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient,
    @GoogleAuthentication private val googleAuthClient: SocialAuthentication,
    private val secureAuthDataStoreProvider: SecureAuthDatastoreProvider,
    private val logger: Logger
) : AuthRepository {

    override suspend fun fetchMe(): Result<UserStatus, DataError.Network> {
        return httpClient
            .get<UserNetwork>("users/me")
            .map { UserStatus(isPremium = it.isPremium, isAnonymous = it.isAnonymous) }
    }

    override suspend fun login(
        email: String,
        password: String
    ): EmptyDataResult<DataError.Network> {
        val formParameters = mapOf(
            "grant_type" to "password",
            "username" to email,
            "password" to password,
            "scope" to "",
            "client_id" to "",
            "client_secret" to ""
        )

        val result = httpClient.postFormUrlEncoded<LoginResponse>(
            route = "auth/login",
            formParameters = formParameters
        )

        if (result is Result.Success) {
            handleAdaptyIdentify(result.data.userId, "Login successful, Adapty identify failed.")
            saveAuthInfo(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    isAnonymous = result.data.isAnonymous,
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
            handleAdaptyIdentify(result.data.userId, "Login successful, Adapty identify failed.")
            saveAuthInfo(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    isAnonymous = result.data.isAnonymous,
                    remainingCredits = result.data.remainingCredits
                )
            )
        } else if (result is Result.Failure) {
            val errorMessage = (result.error as? DataError.Network.Server)?.message.orEmpty()
            logger.logGoogleSignInFailure(errorMessage)
        }
        return result.asEmptyDataResult()
    }

    override suspend fun googleSignIn(): Result<SocialLoginResult, DataError.Network> {
        return try {
            logger.logGoogleSignInAttempt()
            googleAuthClient.connectSocialAccount()?.let { socialLoginResult ->
                logger.logGoogleSignInSuccess()
                Result.Success(socialLoginResult)
            } ?: run {
                val errorMessage = "Google sign-in failed: No result returned"
                logger.logGoogleSignInFailure(errorMessage)
                Result.Failure(DataError.Network.Server(message = errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = e.message ?: "Unknown error during Google sign-in"
            logger.logGoogleSignInFailure(errorMessage)
            Result.Failure(DataError.Network.Server(message = errorMessage))
        }
    }

    override suspend fun anonymousLogin(): EmptyDataResult<DataError.Network> {
        val result = httpClient.post<Unit, LoginResponse>(
            route = "auth/register-anonymous",
            body = Unit
        )
        
        if (result is Result.Success) {
            handleAdaptyIdentify(result.data.userId, "Anonymous login successful, Adapty identify failed.")
            saveAuthInfo(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    isAnonymous = result.data.isAnonymous,
                    remainingCredits = result.data.remainingCredits
                )
            )
        }
        
        return result.asEmptyDataResult()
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
            handleAdaptyIdentify(result.data.id, "Registration successful, Adapty identify failed.")
            saveAuthInfo(
                AuthInfo(
                    accessToken = "",
                    refreshToken = "",
                    userId = result.data.id,
                    isPremium = false,
                    isAnonymous = false,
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
        val hasInviteCode = !inviteCode.isNullOrEmpty()
        logger.logGoogleRegisterAttempt(hasInviteCode)
        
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
            logger.logGoogleRegisterSuccess(hasInviteCode)
            handleAdaptyIdentify(result.data.userId, "Google registration successful, Adapty identify failed.")
            saveAuthInfo(
                AuthInfo(
                    accessToken = result.data.accessToken,
                    refreshToken = result.data.refreshToken,
                    userId = result.data.userId,
                    isPremium = result.data.isPremium,
                    isAnonymous = result.data.isAnonymous,
                    remainingCredits = result.data.remainingCredits
                )
            )
        } else if (result is Result.Failure) {
            val errorMessage = (result.error as? DataError.Network.Server)?.message.orEmpty()
            logger.logGoogleRegisterFailure(errorMessage, hasInviteCode)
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
        val userId = secureAuthDataStoreProvider.readValue().userId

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
        val userId = secureAuthDataStoreProvider.readValue().userId

        val result = httpClient.post<ResendVerificationCodeRequest, Unit>(
            route = "auth/verify-email-resend",
            body = ResendVerificationCodeRequest(userId = userId)
        )
        return result.asEmptyDataResult()
    }

    private fun handleAdaptyIdentify(userId: String, errorMessage: String) {
        Adapty.identify(userId) { error ->
            if (error != null) {
                logger.logAdaptyRegisterFailure(
                    userId = userId,
                    errorMessage = "$errorMessage The error from adapty is $error"
                )
            }
        }
    }

    private suspend fun saveAuthInfo(authInfo: AuthInfo) {
        secureAuthDataStoreProvider.setValue(authInfo)
    }
}
