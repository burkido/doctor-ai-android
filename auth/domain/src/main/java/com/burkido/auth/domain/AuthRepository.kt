package com.burkido.auth.domain

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult

interface AuthRepository {

    suspend fun login(email: String, password: String): EmptyDataResult<DataError.Network>

    suspend fun register(email: String, password: String): EmptyDataResult<DataError.Network>

    suspend fun forgotPassword(email: String): EmptyDataResult<DataError.Network>

    suspend fun resetPassword(token: String, newPassword: String): EmptyDataResult<DataError.Network>
}