package com.burkido.home.data

import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.domain.result.getContentOrNull
import com.burkido.core.domain.result.map
import com.burkido.core.network.delete
import com.burkido.core.network.get
import com.burkido.core.network.post
import com.burkido.home.data.model.request.AddCreditRequest
import com.burkido.home.data.model.request.InviteFriendRequest
import com.burkido.home.data.model.request.RedeemCodeRequest
import com.burkido.home.data.model.response.AddCreditResponse
import com.burkido.home.data.model.response.ExploreTopicItemNetwork
import com.burkido.home.data.model.response.toDomain
import com.burkido.home.domain.ExploreTopicItem
import com.burkido.home.domain.HomeRepository
import com.burkido.home.domain.UserInfo
import io.ktor.client.HttpClient
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient,
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider
) : HomeRepository {

    override suspend fun fetchUserInfo(): Result<UserInfo, DataError.Network> {
        val result = httpClient
            .get<UserNetwork>("users/me")
            .map { it.toDomain() }

        when (result) {
            is Result.Success -> {
                secureAuthDatastoreProvider.setRemainingCredits(result.data.remainingCredits)
                secureAuthDatastoreProvider.setIsAnonymous(result.data.isAnonymous)
            }

            is Result.Failure -> Unit
        }

        return result
    }

    override suspend fun fetchAvailableTopics(): Result<List<ExploreTopicItem>, DataError.Network> {
        return httpClient
            .get<List<ExploreTopicItemNetwork>>("assistant/assistants")
            .map { it.map { topic -> topic.toDomain() } }
    }

    override suspend fun postInviteFriend(invitedFriendEmail: String): EmptyDataResult<DataError.Network> {
        val userId = secureAuthDatastoreProvider.readValue().userId

        return httpClient
            .post<InviteFriendRequest, String>(
                route = "auth/invite-friend",
                body = InviteFriendRequest(
                    inviterId = userId,
                    emailTo = invitedFriendEmail
                )
            )
            .asEmptyDataResult()
    }

    override suspend fun postRedeemCode(redeemCode: String): EmptyDataResult<DataError.Network> {
        val userId = secureAuthDatastoreProvider.readValue().userId

        return httpClient
            .post<RedeemCodeRequest, String>(
                route = "auth/redeem-code",
                body = RedeemCodeRequest(
                    userId = userId,
                    code = redeemCode
                )
            )
            .asEmptyDataResult()
    }

    override suspend fun deleteAccount(): EmptyDataResult<DataError.Network> {
        val result = httpClient
            .delete<String>("users/me")

        result
            .getContentOrNull()
            ?.run { secureAuthDatastoreProvider.clear() }

        return result.asEmptyDataResult()
    }

    override suspend fun postAddCredit(amount: Int): Result<Int, DataError.Network> {
        return httpClient
            .post<AddCreditRequest, AddCreditResponse>(
                route = "users/add-credit/ad",
                body = AddCreditRequest(amount)
            )
            .map { it.credit.toInt() }
    }

    companion object {
        private const val DOCTORS_ASSET = "doctors.json"
    }
}