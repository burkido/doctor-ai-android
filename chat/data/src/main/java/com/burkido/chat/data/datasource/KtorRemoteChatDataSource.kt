package com.burkido.chat.data.datasource

import com.burkido.core.model.data.chat.ChatRequest
import com.burkido.core.model.data.chat.HistoryItem
import com.burkido.core.model.data.chat.ChatResponse
import com.burkido.chat.domain.RemoteChatDataSource
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import com.burkido.core.network.post
import io.ktor.client.HttpClient
import javax.inject.Inject

class KtorRemoteChatDataSource @Inject constructor(
    private val httpClient: HttpClient
) : RemoteChatDataSource {

    override suspend fun postMessage(
        history: List<HistoryItem>,
        message: String,
        namespace: String
    ): Result<ChatResponse, DataError.Network> {
        return httpClient.post(
            route = "chat",
            body = ChatRequest(history, message, namespace)
        )
    }
}