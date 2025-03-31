package com.burkido.chat.remote

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.network.post
import io.ktor.client.HttpClient
import javax.inject.Inject

class KtorRemoteChatDataSource @Inject constructor(
    private val httpClient: HttpClient
) : RemoteChatDataSource {

    override suspend fun postMessage(
        request: ChatRequest
    ): Result<AssistantAnswerResponse, DataError.Network> {
        return httpClient.post<ChatRequest, AssistantAnswerResponse>(
            route = "chat/",
            body = request
        )
    }

    override suspend fun postAddCredit(amount: Int): EmptyDataResult<DataError.Network> {
        return httpClient.post<AddCreditRequest, Unit>(
            route = "chat/add-credit/ad",
            body = AddCreditRequest(amount)
        ).asEmptyDataResult()
    }
}