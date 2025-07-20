package com.burkido.auth.domain

import com.burkido.auth.domain.model.SocialLoginResult
import com.burkido.auth.domain.model.UserStatus
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result

interface AuthRepository {

    suspend fun fetchMe(): Result<UserStatus, DataError.Network>

    suspend fun login(
        email: String,
        password: String
    ): EmptyDataResult<DataError.Network>

    suspend fun loginOverGoogle(googleId: String, email: String, username: String): EmptyDataResult<DataError.Network>

    suspend fun googleSignIn(): Result<SocialLoginResult, DataError.Network>

    suspend fun anonymousLogin(): EmptyDataResult<DataError.Network>

    suspend fun register(
        email: String,
        password: String,
        inviteCode: String?,
        inviterId: String?
    ): EmptyDataResult<DataError.Network>

    suspend fun registerOverGoogle(
        googleId: String,
        email: String,
        fullName: String,
        inviteCode: String?,
        inviterId: String?
    ): EmptyDataResult<DataError.Network>

    suspend fun forgotPassword(email: String): EmptyDataResult<DataError.Network>

    suspend fun resetPassword(
        token: String,
        newPassword: String
    ): EmptyDataResult<DataError.Network>

    suspend fun verifyAccount(code: String): EmptyDataResult<DataError.Network>

    suspend fun resendVerificationCode(): EmptyDataResult<DataError.Network>
}