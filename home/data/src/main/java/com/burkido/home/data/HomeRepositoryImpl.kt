package com.burkido.home.data

import android.content.Context
import com.burkido.core.datastore.SecureDatastoreProvider
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.domain.result.map
import com.burkido.core.network.Dispatcher
import com.burkido.core.network.MedicineAIDispatchers
import com.burkido.core.network.get
import com.burkido.core.network.post
import com.burkido.home.data.model.request.InviteFriendRequest
import com.burkido.home.data.model.request.RedeemCodeRequest
import com.burkido.home.data.model.response.ExploreTopicItemNetwork
import com.burkido.home.data.model.response.toDomain
import com.burkido.home.domain.ExploreTopicItem
import com.burkido.home.domain.HomeRepository
import com.burkido.home.domain.UserInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    @Dispatcher(MedicineAIDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    private val httpClient: HttpClient,
    private val secureDatastoreProvider: SecureDatastoreProvider
) : HomeRepository {

    override suspend fun fetchUserInfo(): Result<UserInfo, DataError.Network> {
        val result = httpClient
            .get<UserNetwork>("users/me")
            .map { it.toDomain() }

        when (result) {
            is Result.Success -> {
                secureDatastoreProvider.setRemainingCredits(result.data.remainingCredits)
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
        val userId = secureDatastoreProvider.readValue().userId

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
        val userId = secureDatastoreProvider.readValue().userId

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

    companion object {
        private const val DOCTORS_ASSET = "doctors.json"
    }
}