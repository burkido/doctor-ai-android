package com.burkido.chat.remote

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import com.burkido.core.network.post
import io.ktor.client.HttpClient
import javax.inject.Inject

// Interface can't get DTO relation so remote data source is in remote module not in data module
class KtorRemoteChatDataSource @Inject constructor(
    private val httpClient: HttpClient
) : RemoteChatDataSource {

    override suspend fun postMessage(
        request: ChatRequest
    ): Result<AssistantAnswerResponse, DataError.Network> {
        return httpClient.post(
            route = "chat",
            body = request
        )
    }
}