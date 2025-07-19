package com.burkido.home.domain

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result

interface HomeRepository {

    suspend fun fetchUserInfo(): Result<UserInfo, DataError.Network>

    suspend fun fetchAvailableTopics(): Result<List<ExploreTopicItem>, DataError.Network>

    suspend fun postInviteFriend(invitedFriendEmail: String): EmptyDataResult<DataError.Network>

    suspend fun postRedeemCode(redeemCode: String): EmptyDataResult<DataError.Network>

    suspend fun deleteAccount(): EmptyDataResult<DataError.Network>

    suspend fun postAddCredit(amount: Int): Result<Int, DataError.Network>
}